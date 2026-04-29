package com.k8smock.store;

import com.k8smock.model.Template;
import java.util.List;

/** 资源Schema模板存储接口 */
public interface TemplateStore {
    List<Template> listAll();
    List<Template> listByResourceKind(String resourceKind);
    Template getByName(String name);
    Template create(Template template);
    Template update(String name, Template template);
    void delete(String name);
    void init(ResourceStore resourceStore);
}
