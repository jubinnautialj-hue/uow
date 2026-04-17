const handlers = {
  ['FETCH_SCORING_SETTING_DRAFT_RECORD'](state, action) {
    return Object.assign({}, state, action.scoringSettingDraftRecord, {
      id: 0,
    });
  },
};

export default handlers;
