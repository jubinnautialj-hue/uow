const handlers = {
  ['FETCHING_CUSTOMER_SCORE_RULE'](state, action) {
    return Object.assign({}, state, {
      isFetching: true,
      isFetched: false,
      error: false,
    });
  },
  ['FETCHED_CUSTOMER_SCORE_RULE'](state, action) {
    const { list } = action.data;
    return Object.assign({}, state, {
      isFetching: false,
      isFetched: true,
      error: false,
      list,
    });
  },
  ['CUSTOMER_SCORE_RULE_ERROR'](state, action) {
    return Object.assign({}, state, {
      isFetching: false,
      error: action.error,
    });
  },
  ['DELETING_CUSTOMER_SCORE_RULE'](state, action) {
    return Object.assign({}, state, {
      isFetching: true,
      isFetched: false,
      error: false,
    });
  },
  ['DELETED_CUSTOMER_SCORE_RULE'](state, action) {
    return Object.assign({}, state, {
      isFetching: false,
      isFetched: true,
      error: false,
    });
  },
  ['ADD_SCORING_SETTING_RECORD'](state, action) {
    const { list } = state;
    return Object.assign({}, state, {
      list: list.concat([action.scoringSettingRecord]),
    });
  },

  ['COPY_SCORING_SETTING_RECORD'](state, action) {
    const { list } = state;
    return Object.assign({}, state, {
      list: list.concat([action.scoringSettingRecord]),
    });
  },
  ['SAVE_CUSTOMER_SCORE_RULE'](state, action) {
    return Object.assign({}, state, {
      isSubmitting: action.status,
    });
  },
};

export default handlers;
