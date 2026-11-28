package pl.put.poznan.sortingmadness.rest;

import org.springframework.web.bind.annotation.*;

@RestController
public class ExampleController {

    @GetMapping(path = "/")
    public String get() {
        return "Hello World!";
    }
}
