package com.ekb.auth.service;

import com.ekb.auth.dto.DeptDTO;

import java.util.List;

/**
 * 部门服务(树形)
 */
public interface DeptService {

    /**
     * 查询部门树
     *
     * @return 部门列表(树形由调用方构建)
     */
    List<DeptDTO> list();

    /**
     * 根据 ID 查询部门
     *
     * @param id 部门ID
     * @return 部门
     */
    DeptDTO getById(Long id);

    /**
     * 新增部门
     *
     * @param dto 部门表单
     * @return 部门ID
     */
    Long add(DeptDTO dto);

    /**
     * 修改部门
     *
     * @param dto 部门表单
     */
    void update(DeptDTO dto);

    /**
     * 删除部门
     *
     * @param id 部门ID
     */
    void delete(Long id);
}
