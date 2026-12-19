package com.vsms.repository;

import com.vsms.entity.JobCardPart;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JobCardPartRepository extends JpaRepository<JobCardPart, Long> {
    List<JobCardPart> findByJobCardId(Long jobCardId);
}
