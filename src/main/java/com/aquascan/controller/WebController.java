package com.aquascan.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class WebController {
    
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("title", "HMPI Analysis Platform");
        return "index";
    }
    
    @GetMapping("/upload")
    public String upload(Model model) {
        model.addAttribute("title", "Upload Dataset");
        return "upload";
    }
    
    @GetMapping("/analysis")
    public String analysis(Model model) {
        model.addAttribute("title", "Analysis Results");
        return "analysis";
    }
    
    @GetMapping("/analysis/samples")
    public String samples(Model model) {
        model.addAttribute("title", "Sample Analysis");
        return "samples";
    }
    
    @GetMapping("/analysis/map")
    public String map(Model model) {
        model.addAttribute("title", "Spatial Analysis");
        return "map";
    }
    
    @GetMapping("/analysis/export")
    public String export(Model model) {
        model.addAttribute("title", "Export Results");
        return "export";
    }
}
