package com.arya.orderflow.client;


import com.arya.orderflow.dto.PortfolioResponse;
import com.arya.orderflow.dto.PositionResponse;
import com.arya.orderflow.exception.PortfolioNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import com.arya.orderflow.exception.PortfolioNotFoundException;


// Outbound http client to communicate with my trading toolkit (external service)
@Component
public class TradingToolkitClient {

    private final RestClient restClient;

    // outbound http client
    // final makes dependency immutable - dep inj

    public TradingToolkitClient(RestClient.Builder builder) {
        this.restClient = builder.baseUrl("http://127.0.0.1:8000").build();
    }

    public String healthCheck() {
      return restClient
              .get()
              .uri("/health")
              .retrieve()
              .body(String.class);

      //restclient -> http get -> append to base url -> send request and retrieve response
        //give me the response body as a String
    };

    public PortfolioResponse portfolioSymbol(String symbol) {
        return restClient
                .get()
                .uri("/portfolio/{symbol}", symbol)
                .retrieve()
                .onStatus(
                        status -> status.value() == 404,
                        (request, response) -> {
                            throw new PortfolioNotFoundException(
                                    "Portfolio not found: " + symbol
                            );
                        }
                )
                .body(PortfolioResponse.class);
    }
    // the builder is only needed for the construction to configure and create the restclient obj

    public PositionResponse[] positions() {
        return restClient
                .get()
                .uri("/positions")
                .retrieve()
                .body(PositionResponse[].class);
    }
    // Python returns a JSON array, which is deserialized
    // into an array of PositionResponse objects.
    //working out next steps .... perhaps grpc -> kafka -> webosocket -> observability tools -> azure and a simple frontend
// onboarding atm

}

//outbound HTTP from java to tradingtoolkit
