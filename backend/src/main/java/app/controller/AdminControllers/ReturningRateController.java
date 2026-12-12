
package app.controller.AdminControllers;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import app.service.ReturningRateService;

@RestController
@RequestMapping("/api/total-users")
public class ReturningRateController {

    private final ReturningRateService returningRateService;

    public ReturningRateController(
            ReturningRateService returningRateService) {

        this.returningRateService = returningRateService;
    }

    // Get Returning User Percentage
    @GetMapping("/returning-rate")
    public ResponseEntity<Double> getReturningRate() {

        double returningRate =
                returningRateService.getReturningRate();

        return ResponseEntity.ok(returningRate);
    }
}
