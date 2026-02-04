package com.jammyhubby.document_management.controller;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.dto.Statistic;
import com.jammyhubby.document_management.dto.UpdateDocumentsRequest;
import com.jammyhubby.document_management.entity.ProcessingResult;
import com.jammyhubby.document_management.service.DocumentService;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/document")
@RequiredArgsConstructor
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/create")
    public DocumentResponse createDocument(@RequestBody CreateDocumentRequest request){
        return documentService.create(request);
    }

    @GetMapping("/{id}")
    public DocumentResponse getDocument(@PathVariable Long id){
        return documentService.getById(id);
    }

    @GetMapping("/list")
    public Page<DocumentResponse> getDocumentList(
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestBody List<Long> ids) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sort).ascending());
        return documentService.getByIds(ids, pageable);
    }

    @PostMapping("/submit")
    public Map<Long, ProcessingResult> submit(@RequestBody UpdateDocumentsRequest request){
        return documentService.trySubmit(request.getIds(), request.getInitiator());
    }

    @PostMapping("/approve")
    public Map<Long, ProcessingResult> approve(@RequestBody UpdateDocumentsRequest request){
        return documentService.tryApprove(request.getIds(), request.getInitiator());
    }

    @PostMapping("/{id}/concurrent-approve")
    public Statistic concurrentApprove (
            @PathVariable Long id,
            @RequestParam(defaultValue = "2") int threads,
            @RequestParam(defaultValue = "5") int attempts) throws InterruptedException {
        return documentService.testConcurrentApprove(id, threads, attempts);
    }
}
