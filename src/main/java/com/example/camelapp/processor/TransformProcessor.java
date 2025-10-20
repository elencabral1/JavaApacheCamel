package com.example.camelapp.processor;
import com.example.camelapp.dto.CustomerDto;
import org.apache.camel.Exchange;
import org.apache.camel.Processor;

public class TransformProcessor implements Processor {
    @Override
    public void process(Exchange exchange) throws Exception {
        CustomerDto dto = exchange.getIn().getBody(CustomerDto.class);
        if (dto.getPhone() != null) {
            String phone = dto.getPhone().replaceAll("[^0-9]", "");
            dto.setPhone(phone);
        }
        exchange.getIn().setBody(dto);
    }
}