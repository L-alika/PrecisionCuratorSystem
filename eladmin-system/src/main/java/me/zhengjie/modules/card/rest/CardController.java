/*
 *  Copyright 2019-2025 Alika
 *
 *  Licensed under the Apache License, Version 2.0 (the "License");
 *  you may not use this file except in compliance with the License.
 *  You may obtain a copy of the License at
 *
 *  http://www.apache.org/licenses/LICENSE-2.0
 *
 *  Unless required by applicable law or agreed to in writing, software
 *  distributed under the License is distributed on an "AS IS" BASIS,
 *  WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  See the License for the specific language governing permissions and
 *  limitations under the License.
 */
package me.zhengjie.modules.card.rest;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import me.zhengjie.annotation.Log;
import me.zhengjie.modules.card.service.CardService;
import me.zhengjie.modules.card.service.dto.CardDto;
import me.zhengjie.modules.card.service.dto.CardQueryCriteria;
import me.zhengjie.modules.card.service.dto.CardVerifyDto;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 卡密Controller
 * @author Alika
 * @date 2024-04-08
 */
@RestController
@RequiredArgsConstructor
@Api(tags = "系统：卡密管理")
@RequestMapping("/api/cards")
public class CardController {

    private final CardService cardService;

    @Log("查询卡密")
    @ApiOperation("查询卡密")
    @GetMapping
    public ResponseEntity<Object> query(CardQueryCriteria criteria, Pageable pageable) {
        return new ResponseEntity<>(cardService.queryAll(criteria, pageable), HttpStatus.OK);
    }

    @Log("查询卡密")
    @ApiOperation("查询卡密所有数据")
    @GetMapping(value = "/all")
    public ResponseEntity<Object> queryAll(CardQueryCriteria criteria) {
        return new ResponseEntity<>(cardService.queryAll(criteria), HttpStatus.OK);
    }

    @Log("查询卡密")
    @ApiOperation("查询卡密详情")
    @GetMapping(value = "/{id}")
    public ResponseEntity<Object> findById(@PathVariable Long id) {
        return new ResponseEntity<>(cardService.findById(id), HttpStatus.OK);
    }

    @Log("新增卡密")
    @ApiOperation("新增卡密")
    @PostMapping
    @PreAuthorize("@el.check('card:add')")
    public ResponseEntity<Object> create(@Validated @RequestBody CardDto resources) {
        return new ResponseEntity<>(cardService.create(resources), HttpStatus.CREATED);
    }

    @Log("修改卡密")
    @ApiOperation("修改卡密")
    @PutMapping
    @PreAuthorize("@el.check('card:edit')")
    public ResponseEntity<Object> update(@Validated @RequestBody CardDto resources) {
        return new ResponseEntity<>(cardService.update(resources), HttpStatus.OK);
    }

    @Log("删除卡密")
    @ApiOperation("删除卡密")
    @DeleteMapping
    @PreAuthorize("@el.check('card:del')")
    public ResponseEntity<Object> delete(@RequestBody Set<Long> ids) {
        cardService.delete(ids);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @Log("导出卡密数据")
    @ApiOperation("导出卡密数据")
    @GetMapping(value = "/download")
    @PreAuthorize("@el.check('card:list')")
    public void download(HttpServletResponse response, CardQueryCriteria criteria) throws IOException {
        cardService.download(response, criteria);
    }

    @Log("批量生成卡密")
    @ApiOperation("批量生成卡密")
    @PostMapping(value = "/batch-generate")
    @PreAuthorize("@el.check('card:add')")
    public ResponseEntity<Object> batchGenerate(@Validated @RequestBody CardDto resources) {
        List<CardDto> cards = cardService.batchGenerate(resources);
        return new ResponseEntity<>(cards, HttpStatus.OK);
    }

    @Log("使用卡密")
    @ApiOperation("使用卡密（分配账号）")
    @PostMapping(value = "/use")
    public ResponseEntity<Object> useCard(@RequestBody Map<String, String> request) {
        String cardCode = request.get("cardCode");
        Long accountId = cardService.useCard(cardCode);
        return new ResponseEntity<>(accountId != null ? accountId : 0, HttpStatus.OK);
    }

    @Log("验证卡密")
    @ApiOperation("验证卡密是否可用")
    @PostMapping(value = "/verify")
    public ResponseEntity<Object> verifyCard(@RequestBody Map<String, String> request) {
        String cardCode = request.get("cardCode");
        CardVerifyDto result = cardService.verifyCard(cardCode);
        return new ResponseEntity<>(result, HttpStatus.OK);
    }

    @Log("清理过期卡密")
    @ApiOperation("清理过期卡密")
    @DeleteMapping(value = "/clean-expired")
    @PreAuthorize("@el.check('card:del')")
    public ResponseEntity<Object> cleanExpiredCards() {
        int count = cardService.cleanExpiredCards();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @Log("更新过期状态")
    @ApiOperation("更新过期卡密状态")
    @PutMapping(value = "/update-expired")
    @PreAuthorize("@el.check('card:edit')")
    public ResponseEntity<Object> updateExpiredStatus() {
        int count = cardService.updateExpiredStatus();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @Log("获取卡密统计")
    @ApiOperation("获取卡密使用统计")
    @GetMapping(value = "/statistics/{id}")
    public ResponseEntity<Object> getStatistics(@PathVariable Long id) {
        Map<String, Object> stats = cardService.getCardStatistics(id);
        return new ResponseEntity<>(stats, HttpStatus.OK);
    }

    @Log("根据条件批量删除卡密")
    @ApiOperation("根据查询条件批量删除卡密")
    @DeleteMapping(value = "/delete-by-criteria")
    @PreAuthorize("@el.check('card:del')")
    public ResponseEntity<Object> deleteByCriteria(@RequestBody CardQueryCriteria criteria) {
        int count = cardService.deleteByCriteria(criteria);
        return new ResponseEntity<>(count, HttpStatus.OK);
    }

    @Log("删除所有过期卡密")
    @ApiOperation("删除所有过期卡密（不限制时间）")
    @DeleteMapping(value = "/delete-all-expired")
    @PreAuthorize("@el.check('card:del')")
    public ResponseEntity<Object> deleteAllExpired() {
        int count = cardService.deleteAllExpired();
        return new ResponseEntity<>(count, HttpStatus.OK);
    }
}
