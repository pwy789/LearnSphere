package com.pwy.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pwy.clients.MediaClient;
import com.pwy.common.CustomException;
import com.pwy.common.PaginationRequest;
import com.pwy.common.PaginationResult;
import com.pwy.common.Result;
import com.pwy.entity.dto.DocParams;
import com.pwy.entity.pojo.VectorDocs;
import com.pwy.repository.VectorDocsRepository;
import com.pwy.service.VectorDocsService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.TextReader;
import org.springframework.ai.reader.markdown.MarkdownDocumentReader;
import org.springframework.ai.reader.markdown.config.MarkdownDocumentReaderConfig;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.core.io.Resource;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;


@RequiredArgsConstructor
@Service
public class VectorDocsServiceImpl extends ServiceImpl<VectorDocsRepository, VectorDocs> implements VectorDocsService {

    private final MediaClient mediaClient;

    private final VectorStore vectorStore;
    @Transactional
    @Override
    public Result uploadVectorFile(MultipartFile file) {
        try {
            String filename = file.getOriginalFilename();
            assert filename != null;
            String type = filename.substring(filename.lastIndexOf(".") + 1); //文件类型
            //上传文件
            String fileUrl = mediaClient.uploadFeign(file, "ai-file");
            int start = fileUrl.lastIndexOf("/"); //从url中提取出md5值，作为文档id
            int end = fileUrl.lastIndexOf(".");
            String docId=fileUrl.substring(start+1,end);
            //保存信息到数据库
            VectorDocs doc=new VectorDocs();
            doc.setDocId(docId);
            doc.setName(filename);
            doc.setSize(file.getSize());
            doc.setUrl(fileUrl);
            doc.setUploadTime(LocalDateTime.now());
            doc.setType(type.toUpperCase());
            save(doc);
            //上传至向量数据库
            switch (type){
                case "txt" ->documentReader(file.getResource(),Map.of("doc_id",docId),(resource,id) ->{
                    TextReader textReader=new TextReader(resource);
                    return textReader.read();

                });
                case "pdf" ->documentReader(file.getResource(),Map.of("doc_id",docId),(resource,id) ->{
                    PagePdfDocumentReader pdfReader=new PagePdfDocumentReader(resource,
                            PdfDocumentReaderConfig.builder()
                                    .withPagesPerDocument(1)
                                    .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults()).build());
                    return pdfReader.read();
                });
                case "md" ->documentReader(file.getResource(),Map.of("doc_id",docId),(resource,id) ->{
                    MarkdownDocumentReader mdReader=new MarkdownDocumentReader(resource,
                            MarkdownDocumentReaderConfig.builder()
                                    .withIncludeCodeBlock(false)
                                    .withAdditionalMetadata("doc_id",docId)
                                    .withHorizontalRuleCreateDocument(false).build());
                    return mdReader.read();
                });
            }
            return Result.success("文档上传成功！");
        } catch (Exception e) {
            e.printStackTrace();
            if(e instanceof DuplicateKeyException){
                throw new CustomException("该文档已经上传过了！");
            }
            throw new CustomException("文档上传失败，请稍后重试！");
        }
    }
    private void documentReader(Resource resource, Map<String,Object> metadata, BiFunction<Resource,Map<String,Object>,List<Document>> callback) {
        String doc_id = (String) metadata.get("doc_id");
        if(doc_id==null) throw new CustomException("必须指定文档id！");
        vectorStore.delete(new FilterExpressionBuilder().eq("doc_id",doc_id).build()); //先删除之前的数据
        List<Document> documents = callback.apply(resource,metadata);
        for (Document document : documents) {
            document.getMetadata().putAll(metadata);
        }
        vectorStore.add(documents);

    }
    @Override
    public Result getDocuments(PaginationRequest<DocParams> params) {
        PaginationResult<VectorDocs> result=new PaginationResult<>(Collections.emptyList(),0L);
        Page<VectorDocs> p=new Page<>(params.getPage(),params.getPageSize());
        LambdaQueryWrapper<VectorDocs> lqw=new LambdaQueryWrapper<>();
        String search = params.getCondition().getSearch();
        lqw.like(StringUtils.isNotBlank(search),VectorDocs::getName,search);
        String sort = params.getCondition().getSort();
        lqw.orderBy(true,sort.equals("asc"),VectorDocs::getUploadTime);
        String type = params.getCondition().getType();
        lqw.eq(StringUtils.isNotBlank(type),VectorDocs::getType,type);
        Page<VectorDocs> pageRes = this.page(p, lqw);
        List<VectorDocs> records = pageRes.getRecords();
        if(records==null||records.isEmpty()){
            result.setTotal(0L);
            return Result.success(result);
        }
        result.setData(records);
        result.setTotal(pageRes.getTotal());
        return Result.success(result);
    }
    @Transactional
    @Override
    public Result batchDelDocuments(List<String> ids) {
        try {
            //清除数据库中的数据
            LambdaQueryWrapper<VectorDocs> lqw=new LambdaQueryWrapper<>();
            lqw.in(VectorDocs::getDocId,ids);
            remove(lqw);
            //清除向量数据库中的记录(目前似乎有bug,使用FilterExpressionBuilder的in方法时会报错,因此这里暂时通过for循环+eq去删除)
           for (String id : ids) {
                vectorStore.delete(new FilterExpressionBuilder().eq("doc_id",id).build());
            }
//            vectorStore.delete(new FilterExpressionBuilder().in("doc_id",ids).build());
            return Result.success("删除成功！");
        }catch (Exception e){
            e.printStackTrace();
            throw new CustomException("删除失败，请稍后重试！");
        }

    }



}
