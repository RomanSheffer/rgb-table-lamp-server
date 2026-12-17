package rgb.lamp.pet.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import rgb.lamp.pet.dto.LampDto;
import rgb.lamp.pet.dto.LampStatusDto;
import rgb.lamp.pet.exceptions.WebClientException;

@Service
public class LampWebClient {

    private final WebClient lampClient;


    public LampWebClient(WebClient.Builder webClientBuilder,
                         @Value("${lamp_url}") String baseUrl) {
        this.lampClient = webClientBuilder
                .baseUrl(baseUrl)
                .build();
    }

    public void sendColor(int lampId, LampDto lampDto) {
         lampClient.post()
                .uri("/api/lamp/color/{id}",lampId )
                .bodyValue(lampDto)
                .retrieve()
                .bodyToMono(LampDto.class)
                .onErrorMap( e-> new WebClientException("ошибка работы lampClient sendColor для led  " + lampId, e,HttpStatus.BAD_GATEWAY) )
                .block();
    }


    public LampStatusDto getStatus() {

        return lampClient.get()
                .uri("/api/lamp/status")
                .retrieve()
                .bodyToMono(LampStatusDto.class)
                .onErrorMap( e-> new WebClientException("ошибка работы lampClient get", e,HttpStatus.BAD_GATEWAY) )

                .block();

    }



}



