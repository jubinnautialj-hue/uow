const handlers = {
  ['FETCH_SCORING_SETTING_RECORD'](state, action) {
    let { scoringSettingRecord } = action;

    return Object.assign({}, scoringSettingRecord, { showType: 'props', showMore: false });
  },

  ['SELECT_SCORING_SETTING_RECORD'](state, action) {
    let { scoringSettingRecord } = action;

    return Object.assign({}, scoringSettingRecord, { showType: 'props', showMore: false });
  },

  ['COPY_ORIGIN_SCORING_SETTING_RECORD'](state, action) {
    let { props, events } = action.scoringSettingRecord;

    return Object.assign(
      {},
      state,
      { id: 0, status: 'draft' },
      { props },
      { events },
      { showType: 'props', showMore: false }
    );
  },

  ['CHANGE_SHOW_TYPE'](state, action) {
    const scoringSettingRecord = Object.assign({}, state, {
      showType: action.showType,
      showMore: false,
    });

    return scoringSettingRecord;
  },

  ['CHANGE_FACTOR'](state, action) {
    let scoringSettingRecord = Object.assign({}, state, {
      [state.showType]: {
        ...state[state.showType],
        factor: action.factor,
      },
    });

    return scoringSettingRecord;
  },

  ['TOGGLE_SHOW_MORE'](state, action) {
    const scoringSettingRecord = Object.assign({}, state, {
      showMore: !state.showMore,
    });

    return scoringSettingRecord;
  },

  ['SAVE_SCORING_SETTING_ITEM'](state, action) {
    let meta = state[state.showType].meta.map((item) => {
      if (item.name === action.scoringSettingItem.name) {
        item = Object.assign({}, action.scoringSettingItem);
      }
      return item;
    });

    let scoringSettingRecord = Object.assign({}, state, {
      [state.showType]: {
        factor: state[state.showType].factor,
        meta,
      },
    });

    return scoringSettingRecord;
  },
};

export default handlers;
