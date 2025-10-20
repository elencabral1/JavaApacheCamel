package com.example.camelapp.route;

import com.example.camelapp.dto.CustomerDto;
import com.example.camelapp.processor.TransformProcessor;
import com.example.camelapp.service.CustomerService;
import org.apache.camel.Exchange;
import org.apache.camel.builder.RouteBuilder;
import org.springframework.stereotype.Component;

@Component
public class ApiToDbRoute extends RouteBuilder {

    private final CustomerService customerService;

    public ApiToDbRoute(CustomerService customerService) {
        this.customerService = customerService;
    }

    @Override
    public void configure() throws Exception {

        // tratamento de erros global simples
        onException(Exception.class)
                .handled(true)
                .log("Erro na rota: ${exception.message}")
                .to("log:error");

        // Rota principal: faz o processamento (exposta como direct: para facilitar testes)
        from("direct:fetchCustomers")
                .routeId("fetch-customers-direct")
                // seta header pra requisição HTTP (se quiser, mas http component costuma usar GET por padrão)
                .setHeader(Exchange.HTTP_METHOD, constant("GET"))
                // chama a API externa definida em application.yml (ex: http://localhost:3000/customers)
                .toD("{{app.externalApi}}")
                // desserializa JSON para array de CustomerDto (precisa do camel-jackson configurado)
                .unmarshal().json(CustomerDto[].class)
                // split para processar cada customer individualmente
                .split(body()).streaming()
                // transforma o objeto (normalizar telefone, validações simples etc.)
                .process(new TransformProcessor())
                // salva utilizando o serviço (método saveIfNotExists recebe CustomerDto)
                .bean(customerService, "saveIfNotExists")
                // após salvar, loga o email/id do cliente salvo
                .log("Cliente salvo: ${body.email}")
                .end();

        // Timer que dispara a rota de fetch periodicamente (a cada 60s).
        // Em desenvolvimento você pode comentar esse bloco para não executar automaticamente.
        from("timer:fetchCustomers?period=60000&delay=1000")
                .routeId("fetch-customers-timer")
                .log("Disparando fetchCustomers via timer")
                .to("direct:fetchCustomers");
    }
}
