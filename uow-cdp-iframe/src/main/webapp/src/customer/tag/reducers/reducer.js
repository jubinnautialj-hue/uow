/**
 * Created by yue on 16/9/19.
 */

import { combineReducers } from 'redux';
import {
  GET_DEAL,
  GET_CONTENT_DIMENSIONS,
  SELECTED_DIMENSIONS,
  RECEIVE_TAG_DIMENSIONS,
  RECEIVE_TAGS,
  TAGS_ACCESS,
  TAG_NAME_CHANGED,
  TAG_DELETED,
  GET_CONTENT_TAGS,
  DIMENSION_RENAMED,
  TAGS_GROUP_CHANGED,
  TAGS_DELETED,
  UPDATE_TAGINGDIALOG,
  TAG_MERGED,
  SET_TAGS_SORTABLE,
  SET_LOADING,
  TAGS_COUNT,
  SELECTED_TAGS,
} from './actions';

var { userReducer } = require('@convertlab/ui-common').common.reduxUser;

function tag_task(state = {}, action) {
  switch (action.type) {
    case UPDATE_TAGINGDIALOG:
      return action.data;
    default:
      return state;
  }
}

function selected_dimension(state = { dimensionKey: 'all', name: '全部', children: [] }, action) {
  switch (action.type) {
    case SELECTED_DIMENSIONS:
      return action.dimension;
    default:
      return state;
  }
}

function selected_tags(state = [], action) {
  switch (action.type) {
    case SELECTED_TAGS:
      return action.tags;
    default:
      return state;
  }
}

function tags_sortable(state = false, action) {
  switch (action.type) {
    case SET_TAGS_SORTABLE:
      return action.tags_sortable;
    default:
      return state;
  }
}

function dimensions(state = [], action) {
  switch (action.type) {
    case RECEIVE_TAG_DIMENSIONS:
      return [...action.data];
    case DIMENSION_RENAMED:
      var new_state = state.map((dimension) => {
        if (dimension.id === action.dimension.id) {
          dimension = Object.assign({ ...dimension }, action.dimension);
        }
        return dimension;
      });
      return new_state;
    case TAGS_GROUP_CHANGED:
      var new_state = state.map((dimension) => {
        if (dimension.dimensionKey === action.dimensionKey) {
          dimension.tagCount = dimension.tagCount + action.tag_ids.length;
        }
        if (dimension.dimensionKey === action.origin_dimension) {
          dimension.tagCount = dimension.tagCount - action.tag_ids.length;
        }
        return dimension;
      });
      return new_state;
    default:
      return state;
  }
}

function tags(state = [], action) {
  switch (action.type) {
    case RECEIVE_TAGS:
      return action.data;
    case TAG_NAME_CHANGED:
      var new_state = state.map((dimension) => {
        if (dimension.id !== action.tag_id) {
          return dimension;
        } else {
          dimension.label = action.tag_name;
          return dimension;
        }
      });
      return new_state;
    case TAG_DELETED:
      var new_state = [...state];
      var index = -1;
      for (var i = 0; i < new_state.length; i++) {
        if (new_state[i].id === action.tag_id) {
          index = i;
          break;
        }
      }
      new_state.splice(index, 1);
      return new_state;

    case TAGS_GROUP_CHANGED:
      var new_state = state.filter((tag) => action.tag_ids.indexOf(tag.id) < 0);
      return new_state;

    case TAGS_DELETED:
      var new_state = [];
      for (var i = 0; i < state.length; i++) {
        var tag = state[i];
        if (action.tag_ids.indexOf(tag.id) < 0) {
          new_state.push(tag);
        }
      }

      return new_state;
    case TAG_MERGED:
      var tags = state.filter((tag) => tag.id !== action.fromTag);
      tags = tags.map((tag) => {
        if (tag.id == action.toTag && action.rename) {
          tag.label = action.rename;
        }
        return tag;
      });
      return tags;
    case 'TAG_UPDATE':
      var tags = [...state];
      for (var i = 0; i < tags.length; i++) {
        if (tags[i].id == action.data.id) {
          tags[i] = Object.assign({ ...tags[i] }, action.data);
          break;
        }
      }
      return tags;
    default:
      return state;
  }
}

function tags_count(state = [], action) {
  switch (action.type) {
    case TAGS_COUNT:
      return action.data;
    default:
      return state;
  }
}

function tags_access(state = {}, action) {
  switch (action.type) {
    case TAGS_ACCESS:
      return action.data;
    default:
      return state;
  }
}

function rights(state = {}, action) {
  return state;
}

function loading(state = false, action) {
  switch (action.type) {
    case SET_LOADING:
      return action.loading;
    default:
      return state;
  }
}

function orderDeal(state = {}, action) {
  switch (action.type) {
    case GET_DEAL:
      return action.data;
    default:
      return state
  }
}

function contentTagDimensions(state = [], action) {
  switch (action.type) {
    case GET_CONTENT_DIMENSIONS:
      return action.data;
    default:
      return state
  }
}

function contentTags(state = [], action) {
  switch (action.type) {
    case GET_CONTENT_TAGS:
      return action.data;
    default:
      return state
  }
}

export default combineReducers({
  orderDeal,
  contentTagDimensions,
  selected_dimension,
  selected_tags,
  tags_sortable,
  dimensions,
  tags,
  tags_count,
  tags_access,
  tag_task,
  rights,
  loading,
  user: userReducer,
  contentTags,
});
