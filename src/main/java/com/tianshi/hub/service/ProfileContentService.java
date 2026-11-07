package com.tianshi.hub.service;

import com.tianshi.hub.entity.Capability;
import com.tianshi.hub.entity.Honor;
import com.tianshi.hub.entity.Milestone;
import com.tianshi.hub.entity.Practice;
import com.tianshi.hub.entity.Profile;
import com.tianshi.hub.repository.CapabilityRepository;
import com.tianshi.hub.repository.HonorRepository;
import com.tianshi.hub.repository.MilestoneRepository;
import com.tianshi.hub.repository.PracticeRepository;
import com.tianshi.hub.repository.ProfileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProfileContentService {
    private final ProfileRepository profileRepository;
    private final HonorRepository honorRepository;
    private final MilestoneRepository milestoneRepository;
    private final CapabilityRepository capabilityRepository;
    private final PracticeRepository practiceRepository;
    public ProfileContentService(ProfileRepository profileRepository, HonorRepository honorRepository, MilestoneRepository milestoneRepository, CapabilityRepository capabilityRepository, PracticeRepository practiceRepository){
        this.profileRepository=profileRepository; this.honorRepository=honorRepository; this.milestoneRepository=milestoneRepository; this.capabilityRepository=capabilityRepository; this.practiceRepository=practiceRepository;
    }
    @Transactional(readOnly=true) public Profile findProfile(){return profileRepository.findFirstByOrderByIdAsc().orElseGet(Profile::new);}
    @Transactional(readOnly=true) public List<Honor> findHonors(){return honorRepository.findAllByOrderBySortOrderAscIdAsc();}
    @Transactional(readOnly=true) public List<Milestone> findMilestones(){return milestoneRepository.findAllByOrderBySortOrderAscIdAsc();}
    @Transactional(readOnly=true) public List<Capability> findCapabilities(){return capabilityRepository.findAllByOrderBySortOrderAscIdAsc();}
    @Transactional(readOnly=true) public List<Practice> findPractices(){return practiceRepository.findAllByOrderBySortOrderAscIdAsc();}
}