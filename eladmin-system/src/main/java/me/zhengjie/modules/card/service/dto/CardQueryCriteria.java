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
package me.zhengjie.modules.card.service.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import me.zhengjie.annotation.Query;
import java.io.Serializable;
import java.util.Date;

/**
 * 卡密查询条件
 * @author Alika
 * @date 2024-04-08
 */
@Data
@ApiModel(value = "CardQueryCriteria", description = "卡密查询条件")
public class CardQueryCriteria implements Serializable {

    @ApiModelProperty(value = "卡密编码")
    @Query(type = Query.Type.INNER_LIKE)
    private String cardCode;

    @ApiModelProperty(value = "卡密名称")
    @Query(type = Query.Type.INNER_LIKE)
    private String cardName;

    @ApiModelProperty(value = "分组ID")
    private Long groupId;

    @ApiModelProperty(value = "卡密类型")
    private String cardType;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "分配状态：null表示未分配，notNull表示已分配")
    private String assignedAccountId;

    @ApiModelProperty(value = "模糊搜索")
    @Query(blurry = "cardCode,cardName")
    private String blurry;

    @ApiModelProperty(value = "到期时间开始")
    private Date expireTimeStart;

    @ApiModelProperty(value = "到期时间结束")
    private Date expireTimeEnd;

    @ApiModelProperty(value = "是否启用")
    private Boolean enabled;

    @ApiModelProperty(value = "使用情况：已用完、未使用、部分使用")
    private String usageStatus;

    @ApiModelProperty(value = "创建时间开始")
    private Date createTimeStart;

    @ApiModelProperty(value = "创建时间结束")
    private Date createTimeEnd;

    @ApiModelProperty(value = "已使用次数最小值")
    private Integer usedCountMin;

    @ApiModelProperty(value = "已使用次数最大值")
    private Integer usedCountMax;
}
