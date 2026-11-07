package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Capability;
import com.tianshi.hub.entity.Honor;
import com.tianshi.hub.entity.Milestone;
import com.tianshi.hub.entity.Practice;
import com.tianshi.hub.entity.Profile;
import com.tianshi.hub.service.ProfileContentService;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

@RestController
public class ProfileApiController {
    private final ProfileContentService service;
    public ProfileApiController(ProfileContentService service){this.service=service;}
    @GetMapping("/api/profile") public ResponseEntity<ApiResponse<ProfilePayload>> profile(){return cached(payload());}
    private ProfilePayload payload(){
        Profile p=service.findProfile();
        return new ProfilePayload(
            new ProfileDto(p.getName(),p.getFocus(),p.getSchool(),p.getMajor(),p.getEducation(),p.getPeriod(),p.getGithub(),p.getGpa(),p.getAvailable(),p.getIcp(),p.getPolice()),
            service.findHonors().stream().map(h -> new HonorDto(h.getYearLabel(),h.getTitle(),h.getLevelLabel())).toList(),
            service.findMilestones().stream().map(m -> new MilestoneDto(m.getPeriodLabel(),m.getCategory(),m.getTitle(),m.getDescription())).toList(),
            service.findCapabilities().stream().map(c -> new CapabilityDto(c.getEn(),c.getTitle(),c.getDescription(), splitTools(c.getTools()))).toList(),
            service.findPractices().stream().map(pr -> new PracticeDto(pr.getPeriodLabel(),pr.getRoleLabel(),pr.getTitle(),pr.getKind(),pr.getDescription(),pr.getTools(),pr.getHref())).toList()
        );
    }
    private List<String> splitTools(String tools){return tools==null||tools.isBlank()?List.of():Arrays.asList(tools.split("\\s*,\\s*"));}
    private <T> ResponseEntity<ApiResponse<T>> cached(T data){return ResponseEntity.ok().cacheControl(CacheControl.maxAge(60,TimeUnit.SECONDS).cachePublic()).body(new ApiResponse<>(true,data));}
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleApiFailure(Exception exception){return ResponseEntity.internalServerError().body(new ApiError(false,new ApiErrorBody("INTERNAL_ERROR","内容暂时无法加载，请稍后再试。")));}
    public record ApiResponse<T>(boolean ok,T data){}
    public record ApiError(boolean ok,ApiErrorBody error){}
    public record ApiErrorBody(String code,String message){}
    public record ProfilePayload(ProfileDto profile,List<HonorDto> honors,List<MilestoneDto> milestones,List<CapabilityDto> capabilities,List<PracticeDto> practices){}
    public record ProfileDto(String name,String focus,String school,String major,String education,String period,String github,String gpa,String available,String icp,String police){}
    public record HonorDto(String year,String title,String level){}
    public record MilestoneDto(String period,String category,String title,String description){}
    public record CapabilityDto(String en,String title,String description,List<String> tools){}
    public record PracticeDto(String period,String role,String title,String kind,String description,String tools,String href){}
}