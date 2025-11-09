package com.aquascan.controller;

import com.aquascan.dto.ApiResponse;
import com.aquascan.dto.GeoJsonFeature;
import com.aquascan.entity.AnalysisSession;
import com.aquascan.entity.Sample;
import com.aquascan.entity.MetalConcentration;
import com.aquascan.entity.User;
import com.aquascan.repository.AnalysisSessionRepository;
import com.aquascan.repository.MetalConcentrationRepository;
import com.aquascan.repository.SampleRepository;
import com.aquascan.repository.UserRepository;
import com.aquascan.service.FileProcessingService;
import com.aquascan.service.HmpiCalculationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class FileUploadController {
    
    @Autowired
    private FileProcessingService fileProcessingService;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private AnalysisSessionRepository analysisSessionRepository;
    
    @Autowired
    private SampleRepository sampleRepository;
    
    @Autowired
    private MetalConcentrationRepository metalConcentrationRepository;
    
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse> uploadFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "No file uploaded", null));
            }
            
            // Process the file
            FileProcessingService.ProcessedData processedData = fileProcessingService.processFile(file);
            
            // Create analysis session
            String fileId = UUID.randomUUID().toString();
            AnalysisSession session = new AnalysisSession(
                fileId, 
                file.getOriginalFilename(), 
                file.getOriginalFilename(), 
                null // No user for now
            );
            analysisSessionRepository.save(session);
            
            // Convert to GeoJSON format
            List<GeoJsonFeature> features = convertToGeoJson(processedData.getSamples());
            
            // Save samples to database
            saveSamplesToDatabase(session, processedData.getSamples());
            
            return ResponseEntity.ok(new ApiResponse(
                "success", 
                "Upload processed successfully", 
                features
            ));
            
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("error", "File processing error: " + e.getMessage(), null));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("error", "Unexpected error: " + e.getMessage(), null));
        }
    }
    
    @GetMapping("/results")
    public ResponseEntity<List<GeoJsonFeature>> getResults() {
        // This would typically get results from a session or user context
        // For now, return empty list
        return ResponseEntity.ok(new ArrayList<>());
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse> registerUser(@RequestBody UserRegistrationRequest request) {
        try {
            if (userRepository.existsByEmail(request.getEmail())) {
                return ResponseEntity.badRequest()
                    .body(new ApiResponse("error", "User already exists", null));
            }
            
            User user = new User(request.getName(), request.getEmail());
            user = userRepository.save(user);
            
            return ResponseEntity.ok(new ApiResponse(
                "success", 
                "User registered", 
                Map.of("user_id", user.getId())
            ));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("error", "Registration failed: " + e.getMessage(), null));
        }
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse> getUser(@PathVariable Long userId) {
        try {
            User user = userRepository.findById(userId).orElse(null);
            if (user == null) {
                return ResponseEntity.notFound().build();
            }
            
            return ResponseEntity.ok(new ApiResponse("success", "User found", user));
            
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                .body(new ApiResponse("error", "Error fetching user: " + e.getMessage(), null));
        }
    }
    
    @GetMapping("/history/{userId}")
    public ResponseEntity<List<AnalysisSession>> getUserHistory(@PathVariable Long userId) {
        try {
            List<AnalysisSession> sessions = analysisSessionRepository.findByUserId(userId);
            return ResponseEntity.ok(sessions);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build();
        }
    }
    
    private List<GeoJsonFeature> convertToGeoJson(List<FileProcessingService.ProcessedSample> samples) {
        List<GeoJsonFeature> features = new ArrayList<>();
        
        for (FileProcessingService.ProcessedSample sample : samples) {
            GeoJsonFeature feature = new GeoJsonFeature();
            feature.setSampleId(sample.getSampleId());
            feature.setNoOfMetals(sample.getNoOfMetals());
            feature.setAllMetalConc(sample.getMetalConcentrations());
            feature.setHmpi(sample.getHmpiValue());
            feature.setCategory(sample.getCategory());
            
            if (sample.getLatitude() != null && sample.getLongitude() != null) {
                GeoJsonFeature.Geometry geometry = new GeoJsonFeature.Geometry();
                geometry.setType("Point");
                geometry.setCoordinates(new double[]{sample.getLongitude(), sample.getLatitude()});
                feature.setGeometry(geometry);
                feature.setLatitudeAndLongitudePresent(true);
            } else {
                feature.setLatitudeAndLongitudePresent(false);
            }
            
            features.add(feature);
        }
        
        return features;
    }
    
    private void saveSamplesToDatabase(AnalysisSession session, List<FileProcessingService.ProcessedSample> samples) {
        for (FileProcessingService.ProcessedSample processedSample : samples) {
            Sample sample = new Sample(
                processedSample.getSampleId(),
                processedSample.getLatitude(),
                processedSample.getLongitude(),
                processedSample.getHmpiValue(),
                processedSample.getCategory(),
                processedSample.getNoOfMetals(),
                session
            );
            
            sample = sampleRepository.save(sample);
            
            // Save metal concentrations
            for (Map.Entry<String, BigDecimal> entry : processedSample.getMetalConcentrations().entrySet()) {
                String metalName = entry.getKey();
                BigDecimal concentration = entry.getValue();
                
                HmpiCalculationService.MetalIndex metalIndex = processedSample.getMetalIndices().get(metalName);
                
                MetalConcentration metalConc = new MetalConcentration(
                    metalName,
                    concentration,
                    metalIndex != null ? metalIndex.getQi() : null,
                    metalIndex != null ? metalIndex.getWi() : null,
                    metalIndex != null ? metalIndex.getSii() : null,
                    sample
                );
                
                metalConcentrationRepository.save(metalConc);
            }
        }
    }
    
    // DTOs
    public static class UserRegistrationRequest {
        private String name;
        private String email;
        
        // Getters and setters
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getEmail() { return email; }
        public void setEmail(String email) { this.email = email; }
    }
}
