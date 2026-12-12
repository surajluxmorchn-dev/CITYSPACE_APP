package app.controller.AdminControllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import app.dto.NotificationGatewayConfigRequest;
import app.dto.NotificationGatewayConfigResponse;
import app.service.NotificationGatewayConfigService;

@RestController
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
@RequestMapping("/api/admin/notification-settings/gateways")

public class NotificationGatewayConfigController {

    @Autowired
    private NotificationGatewayConfigService notificationGatewayConfigService;

    // Fetch all gateway configurations
    @GetMapping
    public ResponseEntity<List<NotificationGatewayConfigResponse>>
            getAllGatewayConfigurations() {

        List<NotificationGatewayConfigResponse> response =
                notificationGatewayConfigService.getAllGatewayConfigurations();

        return ResponseEntity.ok(response);
    }

    // Fetch gateway configuration by channel
    @GetMapping("/{channel}")
    public ResponseEntity<NotificationGatewayConfigResponse>
            getGatewayConfigurationByChannel(
                    @PathVariable String channel) {

        NotificationGatewayConfigResponse response =
                notificationGatewayConfigService
                        .getGatewayConfigurationByChannel(channel);

        return ResponseEntity.ok(response);
    }

    // Create new gateway configuration
    @PostMapping
    public ResponseEntity<NotificationGatewayConfigResponse>
            createGatewayConfiguration(
                    @RequestBody NotificationGatewayConfigRequest request) {

        NotificationGatewayConfigResponse response =
                notificationGatewayConfigService
                        .createGatewayConfiguration(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Update existing gateway configuration
    @PutMapping("/{channel}")
    public ResponseEntity<NotificationGatewayConfigResponse>
            updateGatewayConfiguration(
                    @PathVariable String channel,
                    @RequestBody NotificationGatewayConfigRequest request) {

        NotificationGatewayConfigResponse response =
                notificationGatewayConfigService
                        .updateGatewayConfiguration(channel, request);

        return ResponseEntity.ok(response);
    }
}