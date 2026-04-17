//选择打分设置项
export function selectScoringSettingItem(scoringSettingItem) {
  return {
    type: 'SELECT_SCORING_SETTING_ITEM',
    scoringSettingItem,
  };
}
//取消选择打分设置项
export function deselectScoringSettingItem() {
  return {
    type: 'DESELECT_SCORING_SETTING_ITEM',
  };
}

//修改打分设置项的备注
export function setScoringSettingItemDescription(description) {
  return {
    type: 'SET_SCORING_SETTING_ITEM_DESCRIPTION',
    data: { description },
  };
}

//添加打分设置规则
export function addScoreDefination(scoreDefination) {
  return {
    type: 'ADD_SCORE_DEFINATION',
    scoreDefination,
  };
}

//修改打分设置规则的分数
export function updateScoreDefinationValue(index, value) {
  return {
    type: 'UPDATE_SCORE_DEFINATION_VALUE',
    index,
    value,
  };
}

//修改打分设置规则的Prop
export function updateScoreDefinationProp(index, prop) {
  return {
    type: 'UPDATE_SCORE_DEFINATION_PROP',
    index,
    prop,
  };
}

//修改打分设置规则的Constraint
export function updateScoreDefinationConstraint(index, constraint) {
  return {
    type: 'UPDATE_SCORE_DEFINATION_CONSTRAINT',
    index,
    constraint,
  };
}

//修改打分设置规则的Parameter
export function updateScoreDefinationParameter(index, parameter) {
  return {
    type: 'UPDATE_SCORE_DEFINATION_PARAMETER',
    index,
    parameter,
  };
}

//删除打分设置规则
export function deleteScoreDefination(index) {
  return {
    type: 'DELETE_SCORE_DEFINATION',
    index,
  };
}

//保存打分设置项
export function saveScoringSettingItem(scoringSettingItem) {
  return {
    type: 'SAVE_SCORING_SETTING_ITEM',
    scoringSettingItem,
  };
}
