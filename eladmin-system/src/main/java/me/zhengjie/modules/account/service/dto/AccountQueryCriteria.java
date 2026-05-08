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
package me.zhengjie.modules.account.service.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.annotation.Query;
import java.io.Serializable;

/**
 * 账号查询条件
 * @author Alika
 * @date 2024-04-08
 */
@Data
@ApiModel(value = "AccountQueryCriteria", description = "账号查询条件")
public class AccountQueryCriteria implements Serializable {

    @ApiModelProperty(value = "账号编码")
    @Query(type = Query.Type.INNER_LIKE)
    private String accountCode;

    @ApiModelProperty(value = "账号名称")
    @Query(type = Query.Type.INNER_LIKE)
    private String accountName;

    @ApiModelProperty(value = "分组ID")
    @Query
    private Long groupId;

    @ApiModelProperty(value = "账号类型")
    private String accountType;

    @ApiModelProperty(value = "状态")
    @Query
    private String status;

    @ApiModelProperty(value = "模糊搜索")
    @Query(blurry = "accountCode,accountName")
    private String blurry;
}
