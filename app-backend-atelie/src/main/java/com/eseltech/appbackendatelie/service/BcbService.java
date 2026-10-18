package com.eseltech.appbackendatelie.service;
import com.eseltech.appbackendatelie.DTO.BcbDataResponseDTO;
import com.eseltech.appbackendatelie.repository.ImpostoRepository;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class BcbService {
    private final ImpostoRepository repository;
    private final RabbitTemplate rabbit;
    private final String queue;
    private final long timeout;
    public BcbService(ImpostoRepository repository, RabbitTemplate rabbit,
                      @Value("${bcb.rabbit.queue:bcb.impostos.consultar}") String queue,
                      @Value("${bcb.rabbit.timeout-ms:15000}") long timeout) {
        this.repository = repository; this.rabbit = rabbit; this.queue = queue; this.timeout = timeout;
    }
    public List<BcbDataResponseDTO> buscarPorImposto() {
        List<BcbDataResponseDTO> resultados = new ArrayList<>();
        for (var imposto : repository.findAll()) {
            try {
                Object resposta = rabbit.convertSendAndReceive("", queue, String.valueOf(imposto.getCodigoSgs()), message -> {
                    message.getMessageProperties().setExpiration(Long.toString(timeout));
                    return message;
                });
                if (!(resposta instanceof String texto)) throw new IllegalStateException("Resposta ausente");
                String[] campos = texto.split("\\|", -1);
                if (campos.length != 3 || !"OK".equals(campos[0])) throw new IllegalStateException("Consulta BCB falhou");
                Double.parseDouble(campos[1]);
                var dado = new BcbDataResponseDTO();
                dado.setImposto(imposto); dado.setValor(campos[1]); dado.setData(LocalDate.parse(campos[2]));
                resultados.add(dado);
            } catch (AmqpException | IllegalArgumentException | IllegalStateException ex) {
                throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Não foi possível consultar o microserviço BCB", ex);
            }
        }
        return resultados;
    }
}
