var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export const CommodityCategory = ['goods.prop', 'event.goods'];

export const TYPE_TITLE = {
  Boolean: '是/否',
  Date: '日期',
  DateTime: '日期时间',
  Number: '数字',
  Text: '文本',
};

export const SimpleSearchFilters = (value) => ({
  version: 2,
  logicalOperator: 'and',
  subFilters: [
    {
      logicalOperator: 'or',
      conditions: [
        {
          category: 'goods.prop',
          property: 'name',
          property_type: 'Text',
          parameter: {
            operator: 'contains',
            value: value,
          },
          constraint: {},
          to_string: `${GOODS_DISPLAY.name}属性-${GOODS_DISPLAY.name}名称 → 包含 → ${value}`,
          description: {
            property: `${GOODS_DISPLAY.name}属性-${GOODS_DISPLAY.name}名称`,
            value: `包含 → ${value}`,
            constraint: { descStr: '' },
          },
        },
        {
          category: 'goods.prop',
          property: 'uuid',
          property_type: 'Text',
          parameter: {
            operator: 'contains',
            value: value,
          },
          constraint: {},
          to_string: `${GOODS_DISPLAY.name}属性-唯一识别码 → 包含 → ${value}`,
          description: {
            property: `${GOODS_DISPLAY.name}属性-唯一识别码`,
            value: `包含 → ${value}`,
            constraint: { descStr: '' },
          },
        },
      ],
    },
  ],
});

export const getGoodsGroupFilters = (value, category, isStatic = true) => {
  let filters = {
    version: 2,
    logicalOperator: 'and',
    subFilters: [
      {
        logicalOperator: 'and',
        conditions: [
          {
            category: category || 'goods.list',
            property: 'in',
            parameter: {
              operator: 'in',
              differentList: true,
            },
            constraint: {},
          },
        ],
      },
    ],
  };
  if (isStatic) filters.subFilters[0].conditions[0].parameter.value = value;
  else filters.subFilters[0].conditions[0].parameter.value2 = value;

  return filters;
};

export const getGoodsPropsFilters = (property, property_type) => {
  return {
    version: 2,
    logicalOperator: 'and',
    subFilters: [
      {
        logicalOperator: 'and',
        conditions: [
          {
            category: 'goods.prop',
            property: property,
            property_type: property_type,
            parameter: {
              operator: 'not_empty',
            },
            constraint: {},
          },
        ],
      },
    ],
  };
};

export const getGoodsUserFilters = (property, property_type) => {
  return {
    version: 2,
    logicalOperator: 'and',
    subFilters: [
      {
        logicalOperator: 'and',
        conditions: [
          {
            category: 'customer.goods_user',
            property: property,
            property_type: property_type,
            parameter: {
              operator: 'not_empty',
            },
            constraint: {},
          },
        ],
      },
    ],
  };
};

export const CheckImgExists = (imgurl, success, err) => {
  let ImgObj = new Image(); //判断图片是否存在
  ImgObj.onload = function () {
    success && success(ImgObj);
  };
  ImgObj.onerror = function () {
    err && err(ImgObj);
  };
  ImgObj.src = imgurl;
};

export const GROUP_STATUS = {
  processing: 'InProcess',
  processed: 'Processed',
};
