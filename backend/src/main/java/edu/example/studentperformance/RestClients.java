package edu.example.studentperformance;

import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/** Crea los clientes HTTP con límite de espera: si un microservicio está parado, se avisa en vez de esperar. */
public final class RestClients {

    private RestClients() {
    }

    public static RestTemplate create() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);   // milisegundos
        factory.setReadTimeout(10000);
        return new RestTemplate(factory);
    }
}
