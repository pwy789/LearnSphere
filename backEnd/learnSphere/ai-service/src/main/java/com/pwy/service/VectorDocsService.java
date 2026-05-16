package com.pwy.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.pwy.common.PaginationRequest;
import com.pwy.common.Result;
import com.pwy.entity.dto.DocParams;
import com.pwy.entity.pojo.VectorDocs;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface VectorDocsService extends IService<VectorDocs> {
    Result uploadVectorFile(MultipartFile file);

    Result getDocuments(PaginationRequest<DocParams> params);

    Result batchDelDocuments(List<String> ids);
}
