export const NumberLink = (props) => {
  const { text = '', type, record, number, nullValue = '--', category = 'event.cp_mms' } = props;
  // const { report = {}, template, batch } = record;
  // const number = report[valueKey || type];
  // const templateId = typeof template == 'object' ? template.id : template;
  let link;
  // if (number == null) {
  //   link = nullValue;
  // } else {
  // }


  const templateId = record.templateId
  const count = record[number];
  const batch = record.batchId
  const url = '/application/customer/index.html?query=' + JSON.stringify(getUrlFilter(category, type, templateId, batch));
  link = <a href={url} target="_blank">{count}</a>;
  return <span>{`${text} `}{link}</span>;
};

const getUrlFilter = (category, property, templateId, batchId) => {
  const filters = {
    version: 2,
    logicalOperator: "and",
    subFilters: [{
      logicalOperator: "and",
      conditions: [{
        category: category,
        property: property,
        parameter:{},
        constraint: {
          props: [{
            name: 'attr1',
            parameter: {
              operator: 'equal',
              value: batchId,
              property_type: "Text"
            },
            isAttr: true
          }]
        },
        display:{ category: "cp_mms" }
      }]
    }]
  };

  // const condition = filters.subFilters[0].conditions[0];

  // both email and sms will
  // if (property.indexOf('click_link_in_') > -1) {
  //   condition.parameter = {
  //     operator: 'any',
  //     value: ''
  //   };
  //
  //   condition.constraint.pageId = templateId;
  // } else {
  //   condition.parameter = {
  //     operator: 'equal',
  //     useValueAs: 'targetId',
  //     value: parseInt(templateId)
  //   };
  // }

  return filters;
};
