const handlers = {
  ['SELECT_SCORING_SETTING_ITEM'](state, action) {
    return Object.assign({}, action.scoringSettingItem);
  },
  ['DESELECT_SCORING_SETTING_ITEM'](state, action) {
    return null;
  },

  ['SET_SCORING_SETTING_ITEM_DESCRIPTION'](state, action) {
    return Object.assign({}, state, action.data);
  },

  ['ADD_SCORE_DEFINATION'](state, action) {
    let scoreDefinations = [...state.scoreDefinations];
    scoreDefinations.push(action.scoreDefination);

    return Object.assign({}, state, { scoreDefinations });
  },

  ['UPDATE_SCORE_DEFINATION_VALUE'](state, action) {
    let scoreDefinations = [...state.scoreDefinations];

    scoreDefinations[action.index].value = action.value;

    return Object.assign({}, state, { scoreDefinations });
  },

  ['UPDATE_SCORE_DEFINATION_PROP'](state, action) {
    let scoringSettingItem = { ...state };
    let filter = Object.assign(
      {},
      scoringSettingItem.scoreDefinations[action.index].definition.subFilters[0].conditions[0],
      action.prop,
      { parameter: {}, constraint: {} }
    );
    scoringSettingItem.scoreDefinations[
      action.index
    ].definition.subFilters[0].conditions[0] = filter;

    return scoringSettingItem;
  },

  ['UPDATE_SCORE_DEFINATION_CONSTRAINT'](state, action) {
    let scoringSettingItem = { ...state };

    let constraintInfo =
      scoringSettingItem.scoreDefinations[action.index].definition.subFilters[0].conditions[0]
        .constraint;
    scoringSettingItem.scoreDefinations[
      action.index
    ].definition.subFilters[0].conditions[0].constraint = Object.assign({}, constraintInfo, {
      ...action.constraint,
    });

    return scoringSettingItem;
  },

  ['UPDATE_SCORE_DEFINATION_PARAMETER'](state, action) {
    let scoringSettingItem = { ...state };
    let parameter = Object.assign(
      {},
      scoringSettingItem.scoreDefinations[action.index].definition.subFilters[0].conditions[0]
        .parameter,
      action.parameter
    );
    scoringSettingItem.scoreDefinations[
      action.index
    ].definition.subFilters[0].conditions[0].parameter = parameter;
    return scoringSettingItem;
  },

  ['DELETE_SCORE_DEFINATION'](state, action) {
    let scoreDefinations = [...state.scoreDefinations];

    scoreDefinations.splice(action.index, 1);

    return Object.assign({}, state, { scoreDefinations });
  },
};

export default handlers;
