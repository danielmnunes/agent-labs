package br.dev.eventos.web;

import br.dev.eventos.persistence.EventoRepository;
import br.dev.eventos.persistence.LoteRepository;
import br.dev.eventos.persistence.ReservaRepository;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class EventoApiIntegrationTest {

    private static final String VALID_EVENT = """
            {
              "name": "Spring Summit",
              "description": "Conferência sobre Spring",
              "startsAt": "2026-12-10T20:00:00",
              "endsAt": "2026-12-10T23:00:00",
              "venue": "Centro de Convenções"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventoRepository eventoRepository;

    @Autowired
    private LoteRepository loteRepository;

    @Autowired
    private ReservaRepository reservaRepository;

    // Sem @Transactional na classe: cada requisicao atravessa as fronteiras reais de transacao da aplicacao.
    // O banco em memoria e limpo antes de cada teste para manter os testes independentes entre si.
    // Reservas saem primeiro por causa da FK para ticket_batches.
    @BeforeEach
    void limparBanco() {
        reservaRepository.deleteAll();
        loteRepository.deleteAll();
        eventoRepository.deleteAll();
    }

    @Test
    void createsEventWith201AndLocation() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EVENT))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/events/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.name").value("Spring Summit"))
                .andExpect(jsonPath("$.description").value("Conferência sobre Spring"))
                .andExpect(jsonPath("$.startsAt").value("2026-12-10T20:00:00"))
                .andExpect(jsonPath("$.endsAt").value("2026-12-10T23:00:00"))
                .andExpect(jsonPath("$.venue").value("Centro de Convenções"))
                .andReturn();

        // O Location anunciado precisa apontar para um recurso que a API de fato serve.
        mockMvc.perform(get(result.getResponse().getHeader("Location")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Spring Summit"));
    }

    @Test
    void listsEventsInIdOrder() throws Exception {
        createEvent("Spring Summit");
        createEvent("Java Day");

        mockMvc.perform(get("/api/events"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Spring Summit"))
                .andExpect(jsonPath("$[1].name").value("Java Day"));
    }

    @Test
    void findsEventById() throws Exception {
        MvcResult created = createEvent("Spring Summit");
        long id = idOf(created);

        mockMvc.perform(get("/api/events/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Spring Summit"))
                .andExpect(jsonPath("$.startsAt").value("2026-12-10T20:00:00"));
    }

    @Test
    void returns404WhenEventDoesNotExist() throws Exception {
        mockMvc.perform(get("/api/events/{id}", 999_999))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/resource-not-found"))
                .andExpect(jsonPath("$.title").value("Recurso não encontrado"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Evento com id 999999 não encontrado"));
    }

    @Test
    void returns400WithFieldErrorsWhenNameIsBlank() throws Exception {
        String body = """
                {
                  "name": "   ",
                  "startsAt": "2026-12-10T20:00:00",
                  "endsAt": "2026-12-10T23:00:00"
                }
                """;

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/validation-error"))
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.detail").value("Um ou mais campos são inválidos."))
                .andExpect(jsonPath("$.errors[*].field", hasItem("name")))
                .andExpect(jsonPath("$.errors[*].message", hasItem("não deve estar vazio")));
    }

    @Test
    void returns400WithFieldErrorsWhenDatesAreMissing() throws Exception {
        String body = """
                {
                  "name": "Spring Summit"
                }
                """;

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[*].field", hasItem("startsAt")))
                .andExpect(jsonPath("$.errors[*].field", hasItem("endsAt")));
    }

    @Test
    void returns400WhenPeriodIsInvalid() throws Exception {
        String body = """
                {
                  "name": "Spring Summit",
                  "startsAt": "2026-12-10T23:00:00",
                  "endsAt": "2026-12-10T20:00:00"
                }
                """;

        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.type").value("https://errors.eventos.dev/validation-error"))
                .andExpect(jsonPath("$.detail").value("Um ou mais campos são inválidos."))
                .andExpect(jsonPath("$.errors[*].field", hasItem("endsAt")))
                .andExpect(jsonPath("$.errors[*].message", hasItem("deve ser posterior a startsAt")));
    }

    @Test
    void returns400WhenBodyIsMalformed() throws Exception {
        mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors[0].field").value("body"));
    }

    private MvcResult createEvent(String name) throws Exception {
        String body = """
                {
                  "name": "%s",
                  "startsAt": "2026-12-10T20:00:00",
                  "endsAt": "2026-12-10T23:00:00"
                }
                """.formatted(name);

        return mockMvc.perform(post("/api/events")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andReturn();
    }

    private static long idOf(MvcResult result) throws Exception {
        Number id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");
        return id.longValue();
    }
}
