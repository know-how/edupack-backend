package com.edupack.hostelmanagement.services;

import com.edupack.commons.service.DomainService;
import com.edupack.hostelmanagement.Models.HostelComment;
import com.edupack.hostelmanagement.services.commands.CreateHostelComment;
import org.springframework.stereotype.Service;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.hostelmanagement.services
 * @Date 28/7/2023
 */
@Service
public interface HostelCommentService extends DomainService<HostelComment, CreateHostelComment,CreateHostelComment> {
}
