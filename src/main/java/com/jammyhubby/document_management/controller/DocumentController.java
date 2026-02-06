package com.jammyhubby.document_management.controller;

import com.jammyhubby.document_management.dto.CreateDocumentRequest;
import com.jammyhubby.document_management.dto.DocumentFilterPageRequest;
import com.jammyhubby.document_management.dto.DocumentResponse;
import com.jammyhubby.document_management.dto.DocumentSortPageRequest;
import com.jammyhubby.document_management.dto.Statistic;
import com.jammyhubby.document_management.dto.UpdateDocumentsRequest;
import com.jammyhubby.document_management.entity.ProcessingResult;
import com.jammyhubby.document_management.service.DocumentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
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
    public DocumentResponse createDocument(@Valid @RequestBody CreateDocumentRequest request){
        return documentService.create(request);
    }

    @GetMapping("/{id}")
    public DocumentResponse getDocument(@PathVariable Long id){
        return documentService.getById(id);
    }

    @GetMapping("/list")
    public Page<DocumentResponse> getDocumentList(
            @ModelAttribute DocumentSortPageRequest request,
            @RequestBody List<Long> ids) {
        return documentService.getByIds(ids, request);
    }

    @GetMapping("/all")
    public Page<DocumentResponse> getAll(@ModelAttribute DocumentFilterPageRequest request){
        return documentService.getAll(request);
    }

    @PostMapping("/submit")
    public Map<Long, ProcessingResult> submit(@RequestBody UpdateDocumentsRequest request){
        return documentService.trySubmit(request.getIds(), request.getInitiator());
    }

    @PostMapping("/approve")
    public Map<Long, ProcessingResult> approve(@Valid @RequestBody UpdateDocumentsRequest request){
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
