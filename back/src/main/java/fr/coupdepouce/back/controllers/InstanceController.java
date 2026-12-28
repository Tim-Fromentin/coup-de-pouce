package fr.coupdepouce.back.controllers;

import fr.coupdepouce.back.dto.InstanceDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("api/instance")
public class InstanceController {
    private final String instanceName;


    public InstanceController(@Value("${app.instance.name}") String instanceName) {
        this.instanceName = instanceName;
    }

    @GetMapping("")
    public InstanceDto getInstance() {
        return new InstanceDto(instanceName);
    }
}
