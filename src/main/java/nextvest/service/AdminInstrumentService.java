package nextvest.service;

import nextvest.exception.BusinessException;
import nextvest.model.Instrument;
import nextvest.repository.InstrumentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientResponseException;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Gestión de instrumentos para el panel de administración.
 * A diferencia del mercado (que solo muestra los activos), acá se ven todos, incluidos los inactivos.
 * El precio de un instrumento nuevo no se carga a mano: se pide a IOL al crearlo.
 */
@Service
public class AdminInstrumentService {

    private static final Logger log = LoggerFactory.getLogger(AdminInstrumentService.class);

    private final InstrumentRepository instrumentRepository;
    private final InstrumentService instrumentService;
    private final IolClient iolClient;

    public AdminInstrumentService(InstrumentRepository instrumentRepository,
                                  InstrumentService instrumentService,
                                  IolClient iolClient) {
        this.instrumentRepository = instrumentRepository;
        this.instrumentService = instrumentService;
        this.iolClient = iolClient;
    }

    public List<Instrument> listAll() {
        return instrumentRepository.findAll().stream()
                .sorted(Comparator.comparing(i -> i.getTicker() == null ? "" : i.getTicker(),
                        String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Instrument create(Instrument instrument) {
        instrumentService.normalizeAndValidate(instrument);

        String ticker = instrument.getTicker().trim().toUpperCase();
        for (Instrument existing : instrumentRepository.findAll()) {
            if (existing.getTicker() != null && existing.getTicker().equalsIgnoreCase(ticker)) {
                throw new BusinessException("Ya existe un instrumento con ese ticker");
            }
        }

        instrument.setId(null);
        instrument.setName(instrument.getName().trim());
        instrument.setTicker(ticker);

        // El precio lo informa IOL; si no reconoce el ticker, el instrumento no se crea.
        IolClient.Quote quote = fetchQuote(instrument);
        instrument.setCurrentPrice(quote.price());
        instrument.setDailyChangePercent(quote.changePercent());
        return instrumentService.save(instrument);
    }

    public void toggle(Integer id) {
        instrumentService.toggleActive(id);
    }

    private IolClient.Quote fetchQuote(Instrument instrument) {
        if (!iolClient.isConfigured()) {
            throw new BusinessException("La conexión con IOL no está configurada");
        }
        Optional<IolClient.Quote> quote;
        try {
            quote = iolClient.getQuoteFor(instrument.getType(), instrument.getTicker());
        } catch (RestClientResponseException e) {
            int status = e.getStatusCode().value();
            if (status == 404 || status == 400) {
                throw new BusinessException("IOL no encontró ese ticker");
            }
            log.warn("IOL respondió {} al consultar {}", status, instrument.getTicker());
            throw new BusinessException(
                    "No pudimos consultar IOL en este momento. Intentá de nuevo más tarde");
        } catch (Exception e) {
            log.warn("No se pudo consultar IOL para {}: {}", instrument.getTicker(), e.getMessage());
            throw new BusinessException(
                    "No pudimos consultar IOL en este momento. Intentá de nuevo más tarde");
        }
        return quote.orElseThrow(() -> new BusinessException("IOL no encontró ese ticker"));
    }
}
