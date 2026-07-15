package com.ekb.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ekb.auth.dto.DeptDTO;
import com.ekb.auth.entity.Dept;
import com.ekb.auth.mapper.DeptMapper;
import com.ekb.auth.service.DeptService;
import com.ekb.common.exception.BizException;
import com.ekb.common.result.ResultCode;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 部门服务实现
 */
@Service
public class DeptServiceImpl implements DeptService {

    private final DeptMapper deptMapper;

    public DeptServiceImpl(DeptMapper deptMapper) {
        this.deptMapper = deptMapper;
    }

    @Override
    public List<DeptDTO> list() {
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByAsc(Dept::getSort);
        List<Dept> depts = deptMapper.selectList(wrapper);
        return depts.stream().map(d -> {
            DeptDTO dto = new DeptDTO();
            BeanUtils.copyProperties(d, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    @Override
    public DeptDTO getById(Long id) {
        Dept dept = deptMapper.selectById(id);
        if (dept == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        DeptDTO dto = new DeptDTO();
        BeanUtils.copyProperties(dept, dto);
        return dto;
    }

    @Override
    public Long add(DeptDTO dto) {
        Dept dept = new Dept();
        BeanUtils.copyProperties(dto, dept);
        // 维护 ancestors
        fillAncestors(dept);
        deptMapper.insert(dept);
        return dept.getId();
    }

    @Override
    public void update(DeptDTO dto) {
        Dept exist = deptMapper.selectById(dto.getId());
        if (exist == null) {
            throw new BizException(ResultCode.NOT_FOUND);
        }
        Dept dept = new Dept();
        BeanUtils.copyProperties(dto, dept);
        // 维护 ancestors
        fillAncestors(dept);
        deptMapper.updateById(dept);
    }

    @Override
    public void delete(Long id) {
        // 校验是否有子部门
        LambdaQueryWrapper<Dept> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Dept::getParentId, id);
        Long count = deptMapper.selectCount(wrapper);
        if (count > 0) {
            throw new BizException("存在子部门,不允许删除");
        }
        deptMapper.deleteById(id);
    }

    /**
     * 填充祖级列表(parentId=0 表示根,ancestors=0;否则 ancestors=父ancestors,父id)
     */
    private void fillAncestors(Dept dept) {
        if (dept.getParentId() == null || dept.getParentId() == 0L) {
            dept.setParentId(0L);
            dept.setAncestors("0");
            return;
        }
        Dept parent = deptMapper.selectById(dept.getParentId());
        if (parent == null) {
            throw new BizException("父部门不存在");
        }
        dept.setAncestors(parent.getAncestors() + "," + parent.getId());
    }
}
