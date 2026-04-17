let Operators = {
  Text: [
    { label: '等于', name: 'equal', style: 'text' },
    { label: '不等于', name: 'not_equal', style: 'text' },
    { label: '包含', name: 'contains', style: 'text' },
    { label: '不包含', name: 'not_contain', style: 'text' },
    { label: '为空', name: 'empty', style: 'none' },
    { label: '不为空', name: 'not_empty', style: 'none' },
  ],
  Number: [
    { label: '等于', name: 'equal', style: 'text' },
    { label: '不等于', name: 'not_equal', style: 'text' },
    { label: '大于', name: 'greater_than', style: 'text' },
    { label: '大等于', name: 'greater_than_equal', style: 'text' },
    { label: '小于', name: 'less_than', style: 'text' },
    { label: '小等于', name: 'less_than_equal', style: 'text' },
    { label: '为空', name: 'empty', style: 'none' },
    { label: '不为空', name: 'not_empty', style: 'none' },
  ],
  Date: [
    { label: '等于', name: 'equal', style: 'date' },
    { label: '不等于', name: 'not_equal', style: 'date' },
    { label: '晚于', name: 'greater_than', style: 'date' },
    { label: '晚于(含)', name: 'greater_than_equal', style: 'date' },
    { label: '早于', name: 'less_than', style: 'date' },
    { label: '早于(含)', name: 'less_than_equal', style: 'date' },
    { label: '为空', name: 'empty', style: 'none' },
    { label: '不为空', name: 'not_empty', style: 'none' },
    { label: '区间', name: 'between', style: 'rangedate' },
  ],
  Boolean: [
    { label: '是', name: 'equal_true', style: 'none' },
    { label: '否', name: 'equal_false', style: 'none' },
    //{label:'为空',name:'empty',style:'none'},
    //{label:'不为空',name:'not_empty',style:'none'}
  ],
  DropDown: [
    { label: '等于', name: 'one_of', style: 'dropdown' },
    { label: '不等于', name: 'none_of', style: 'dropdown' },
    { label: '为空', name: 'empty', style: 'none' },
    { label: '不为空', name: 'not_empty', style: 'none' },
  ],
  wechat: [
    { label: '等于', name: 'equal', style: 'dropdown' },
    { label: '任意', name: 'any', style: 'dropdown' },
  ],
  page: [
    { label: '等于', name: 'equal', style: 'dropdown' },
    { label: '任意', name: 'any', style: 'dropdown' },
  ],
  deal: [{ label: '等于', name: 'contains', style: 'text' }],
  c_events: [{ label: '等于', name: 'any', style: 'none' }],
  contentTag: [
    { label: '次数 等于', name: 'equal', style: 'text' },
    { label: '次数 不等于', name: 'not_equal', style: 'text' },
    { label: '次数 大于', name: 'greater_than', style: 'text' },
    { label: '次数 大等于', name: 'greater_than_equal', style: 'text' },
    { label: '次数 小于', name: 'less_than', style: 'text' },
    { label: '次数 小等于', name: 'less_than_equal', style: 'text' },
    { label: '次数 无', name: 'notDoEvent', style: 'text' },
  ],
};

Operators.Phone = Operators.Text;
Operators.Money = Operators.Number;
Operators.EMail = Operators.Text;
Operators.LongText = Operators.Text;
Operators.Province = Operators.Text;
Operators.City = Operators.Text;
Operators.Country = Operators.DropDown;
Operators.Gender = Operators.DropDown;
Operators.CustomerSource = Operators.DropDown;
Operators.CustomerType = Operators.DropDown;
Operators.CustomerStage = Operators.DropDown;
Operators.DateTime = Operators.Date;

export { Operators };
