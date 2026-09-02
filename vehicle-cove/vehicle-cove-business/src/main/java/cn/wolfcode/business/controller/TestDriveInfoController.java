package cn.wolfcode.business.controller;


import cn.wolfcode.business.domain.TestDriveInfo;
import cn.wolfcode.business.service.ITestDriveInfoService;
import cn.wolfcode.common.core.controller.BaseController;
import cn.wolfcode.common.core.domain.AjaxResult;
import cn.wolfcode.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/business/driveInfo")
public class TestDriveInfoController extends BaseController {

    @Autowired
    private ITestDriveInfoService testDriveInfoService;


    /**
     * 查询试驾列表
     *
     * @param testDriveInfo 试驾对象
     * @return 列表
     */

    @GetMapping("/list")
    public TableDataInfo list(TestDriveInfo testDriveInfo) {

        startPage();
        List<TestDriveInfo> list = testDriveInfoService.selectDriveInfoList(testDriveInfo);
        return getDataTable(list);
    }

    /**
     * 查询单个试驾
     *
     * @param id 试驾id
     * @return 试驾对象
     */
    @GetMapping("/{id}")
    public AjaxResult driveInfo(@PathVariable("id") Long id) {

        return success(testDriveInfoService.getById(id));
    }


    /**
     * 新增试驾
     *
     * @param testDriveInfo 试驾对象
     * @return 结果
     */
    @PostMapping
    public AjaxResult add(@RequestBody TestDriveInfo testDriveInfo) {

        return toAjax(testDriveInfoService.save(testDriveInfo));
    }

    /**
     * 修改试驾
     *
     * @param testDriveInfo 试驾对象
     * @return 结果
     */
    @PutMapping
    public AjaxResult edit(@RequestBody TestDriveInfo testDriveInfo) {

        return toAjax(testDriveInfoService.updateById(testDriveInfo));
    }

    /**
     * 用户反馈（局部修改）
     *
     * @param testDriveInfo 试驾对象
     * @return 结果
     */
    @PatchMapping("/feedback")
    public AjaxResult feedback(@RequestBody TestDriveInfo testDriveInfo) {

        return toAjax(testDriveInfoService.updateFeedback(testDriveInfo));
    }


    /**
     * 软删除（局部修改）
     *
     * @param id 试驾id
     * @return 结果
     */
    @PatchMapping("/{id}")
    public AjaxResult delete(@PathVariable("id") Long id) {

        return toAjax(testDriveInfoService.removeById(id));
    }
}
