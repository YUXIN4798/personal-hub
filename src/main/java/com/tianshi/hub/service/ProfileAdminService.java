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
public class ProfileAdminService {
    private final ProfileRepository profileRepository;
    private final HonorRepository honorRepository;
    private final MilestoneRepository milestoneRepository;
    private final CapabilityRepository capabilityRepository;
    private final PracticeRepository practiceRepository;
    public ProfileAdminService(ProfileRepository profileRepository, HonorRepository honorRepository, MilestoneRepository milestoneRepository, CapabilityRepository capabilityRepository, PracticeRepository practiceRepository){
        this.profileRepository=profileRepository; this.honorRepository=honorRepository; this.milestoneRepository=milestoneRepository; this.capabilityRepository=capabilityRepository; this.practiceRepository=practiceRepository;
    }
    @Transactional public Profile saveProfile(Profile p){return profileRepository.save(p);}
    @Transactional public Honor saveHonor(Honor h){return honorRepository.save(h);}
    @Transactional public Milestone saveMilestone(Milestone m){return milestoneRepository.save(m);}
    @Transactional public Capability saveCapability(Capability c){return capabilityRepository.save(c);}
    @Transactional public Practice savePractice(Practice p){return practiceRepository.save(p);}
    @Transactional public void deleteHonor(Long id){honorRepository.deleteById(id);}
    @Transactional public void deleteMilestone(Long id){milestoneRepository.deleteById(id);}
    @Transactional public void deleteCapability(Long id){capabilityRepository.deleteById(id);}
    @Transactional public void deletePractice(Long id){practiceRepository.deleteById(id);}
}