import { createReducer } from './reduxUtility';

import scoringSettingRecordDraftHandlers from './handlers/scoringSettingRecordDraftHandlers';
export const scoringSettingDraftRecord = createReducer(
  {
    id: 0,
    name: '打分规则',
    createdByName: '',
    dateCreated: '',
    updatedByName: '',
    lastUpdated: '',
    description: '',
    originId: 0,
    status: '',
    props: {
      factor: 0,
      meta: [],
    },
    events: {
      factor: 0,
      meta: [],
    },
  },
  scoringSettingRecordDraftHandlers
);

import scoringSettingRecordIDHandlers from './handlers/scoringSettingRecordIDHandlers';
export const scoringSettingRecordID = createReducer(0, scoringSettingRecordIDHandlers);

import customerScoreRuleHandlers from './handlers/customerScoreRuleHandlers';
export const customerScoreRule = createReducer(
  {
    isFetching: false,
    isFetched: false,
    isSubmitting: false,
    isSubmitted: false,
    error: false,
    list: [],
  },
  customerScoreRuleHandlers
);

import scoringSettingRecordHandlers from './handlers/scoringSettingRecordHandlers';
export const scoringSettingRecord = createReducer(
  {
    id: 0,
    name: '打分规则',
    createdByName: '',
    dateCreated: '',
    updatedByName: '',
    lastUpdated: '',
    description: '',
    status: '',
    showType: 'props',
    showMore: false,
    props: {
      factor: 0,
      meta: [],
    },
    events: {
      factor: 0,
      meta: [],
    },
  },
  scoringSettingRecordHandlers
);

import scoringSettingItemHandlers from './handlers/scoringSettingItemHandlers';
export const scoringSettingItem = createReducer(null, scoringSettingItemHandlers);

import currentStepHandlers from './handlers/currentStepHandlers';
export const currentStep = createReducer(0, currentStepHandlers);

export const rights = createReducer(null, {});

import metasHandlers from './handlers/metasHandlers';
export const metas = createReducer(
  {
    isFetching: false,
    isFetched: false,
    error: false,
    metas: {},
  },
  metasHandlers
);
