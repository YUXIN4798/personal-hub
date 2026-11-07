package com.tianshi.hub.controller;

import com.tianshi.hub.entity.Capability;
import com.tianshi.hub.entity.Honor;
import com.tianshi.hub.entity.Milestone;
import com.tianshi.hub.entity.Practice;
import com.tianshi.hub.entity.Profile;
import com.tianshi.hub.repository.CapabilityRepository;
import com.tianshi.hub.repository.HonorRepository;
import com.tianshi.hub.repository.MilestoneRepository;
import com.tianshi.hub.repository.PracticeRepository;
import com.tianshi.hub.service.ProfileAdminService;
import com.tianshi.hub.service.ProfileContentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/profile")
public class ProfileAdminController {
    private final ProfileContentService content;
    private final ProfileAdminService admin;
    private final HonorRepository honorRepository;
    private final MilestoneRepository milestoneRepository;
    private final CapabilityRepository capabilityRepository;
    private final PracticeRepository practiceRepository;
    public ProfileAdminController(ProfileContentService content, ProfileAdminService admin, HonorRepository honorRepository, MilestoneRepository milestoneRepository, CapabilityRepository capabilityRepository, PracticeRepository practiceRepository){
        this.content=content; this.admin=admin; this.honorRepository=honorRepository; this.milestoneRepository=milestoneRepository; this.capabilityRepository=capabilityRepository; this.practiceRepository=practiceRepository;
    }
    @GetMapping public String edit(Model model){model.addAttribute("profile",content.findProfile());model.addAttribute("pageTitle","个人资料");return "admin/profile/form";}
    @PostMapping public String save(@ModelAttribute Profile form){Profile existing=content.findProfile();if(existing.getId()!=null)form.setId(existing.getId());admin.saveProfile(form);return "redirect:/admin/profile";}
    @GetMapping("/honors") public String honors(Model model){model.addAttribute("honors",content.findHonors());model.addAttribute("pageTitle","荣誉与奖项");return "admin/profile/honors";}
    @PostMapping("/honors/save") public String saveHonor(@ModelAttribute Honor h){if(h.getTitle()!=null&&!h.getTitle().isBlank())admin.saveHonor(h);return "redirect:/admin/profile/honors";}
    @PostMapping("/honors/{id}/delete") public String deleteHonor(@PathVariable Long id){admin.deleteHonor(id);return "redirect:/admin/profile/honors";}
    @GetMapping("/milestones") public String milestones(Model model){model.addAttribute("milestones",content.findMilestones());model.addAttribute("pageTitle","时间线");return "admin/profile/milestones";}
    @PostMapping("/milestones/save") public String saveMilestone(@ModelAttribute Milestone m){if(m.getTitle()!=null&&!m.getTitle().isBlank())admin.saveMilestone(m);return "redirect:/admin/profile/milestones";}
    @PostMapping("/milestones/{id}/delete") public String deleteMilestone(@PathVariable Long id){admin.deleteMilestone(id);return "redirect:/admin/profile/milestones";}
    @GetMapping("/capabilities") public String capabilities(Model model){model.addAttribute("capabilities",content.findCapabilities());model.addAttribute("pageTitle","能力");return "admin/profile/capabilities";}
    @PostMapping("/capabilities/save") public String saveCapability(@ModelAttribute Capability c){if(c.getTitle()!=null&&!c.getTitle().isBlank())admin.saveCapability(c);return "redirect:/admin/profile/capabilities";}
    @PostMapping("/capabilities/{id}/delete") public String deleteCapability(@PathVariable Long id){admin.deleteCapability(id);return "redirect:/admin/profile/capabilities";}
    @GetMapping("/practices") public String practices(Model model){model.addAttribute("practices",content.findPractices());model.addAttribute("pageTitle","实践项目");return "admin/profile/practices";}
    @PostMapping("/practices/save") public String savePractice(@ModelAttribute Practice p){if(p.getTitle()!=null&&!p.getTitle().isBlank())admin.savePractice(p);return "redirect:/admin/profile/practices";}
    @PostMapping("/practices/{id}/delete") public String deletePractice(@PathVariable Long id){admin.deletePractice(id);return "redirect:/admin/profile/practices";}
}