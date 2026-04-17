var TagService = require('@convertlab/ui-common').service.user.tag;
var MetaService = require('@convertlab/ui-common').service.meta.meta;
import { ShareButton } from '@convertlab/ui-common';
var ResourceService = require('@convertlab/ui-common').service.content.resource;
var list = require('@convertlab/ui-common').service.meta.list;
import { message } from 'antd';

export const FETCH_TAGS = 'FETCH_TAGS';
export const RECEIVE_TAG_DIMENSIONS = 'RECEIVE_TAG_DIMENSIONS';
export const SELECTED_DIMENSIONS = 'SELECTED_DIMENSIONS';
export const RECEIVE_TAGS = 'RECEIVE_TAGS';
export const TAGS_COUNT = 'TAGS_COUNT';
export const TAGS_ACCESS = 'TAGS_ACCESS';
export const TAG_NAME_CHANGED = 'TAG_NAME_CHANGED';
export const TAG_DELETED = 'TAG_DELETED';
export const TAGS_DELETED = 'TAGS_DELETED';
export const TAG_ADDED = 'TAG_ADDED';
export const TAG_MERGED = 'TAG_MERGED';
export const TAGS_GROUP_CHANGED = 'TAG_GROUP_CHANGED';
export const DIMENSION_RENAMED = 'DIMENSION_RENAMED';
export const UPDATE_TAGINGDIALOG = 'UPDATE_TAGINGDIALOG';
export const SET_TAGS_SORTABLE = 'SET_TAGS_SORTABLE';
export const GET_DEAL = 'GET_DEAL';
export const GET_CONTENT_DIMENSIONS = 'GET_CONTENT_DIMENSIONS';
export const GET_CONTENT_TAGS = 'GET_CONTENT_TAGS';
export const SET_LOADING = 'SET_LOADING';
export const SELECTED_TAGS = 'SELECTED_TAGS';

export function selected_dimension(dimension) {
  return {
    type: SELECTED_DIMENSIONS,
    dimension: dimension,
  };
}

export function selected_tags(tags) {
  return {
    type: SELECTED_TAGS,
    tags: tags,
  };
}

export function set_tags_sortable(sortable) {
  return {
    type: SET_TAGS_SORTABLE,
    tags_sortable: sortable,
  };
}

export function tag_name_changed(tag_id, tag_name) {
  return {
    type: TAG_NAME_CHANGED,
    tag_id: tag_id,
    tag_name: tag_name,
  };
}

export function tag_update(data) {
  return {
    type: 'TAG_UPDATE',
    data: data,
  };
}

function dimension_renamed(dimension) {
  return {
    type: DIMENSION_RENAMED,
    dimension: dimension,
  };
}

function tags_group_changed(tag_ids, dimensionKey, origin_dimension) {
  return {
    type: TAGS_GROUP_CHANGED,
    tag_ids: tag_ids,
    dimensionKey: dimensionKey,
    origin_dimension: origin_dimension,
  };
}

function receiveDimensions(data) {
  return {
    type: RECEIVE_TAG_DIMENSIONS,
    data: data,
  };
}

export function fetch_all_dimensions() {
  return (dispatch) => {
    TagService.queryAllTagsWithCount().then((response) => {
      dispatch(receiveDimensions(response));
    });
  };
}

export function fetch_tags(
  dimension = 'all',
  page = 1,
  q = null,
  sidx = null,
  sord = null,
  filterType = '',
  valueAble
) {
  return (dispatch) => {
    const queryData = {
      q,
      page,
      rows: 20,
      dimension: dimension === 'all' ? null : dimension,
      sidx: sidx === 'count' ? null : 'dateCreated', //不支持按次数排序
      sord: sidx === 'count' ? null : sord || 'desc',
      type: false,
      filterType,
      valueAble,
    };
    TagService.query(queryData).done(function (data) {
      var ruleIds = [];
      var dynamicTagsId = [];
      var staticTagsId = [];
      var allTags = data.rows.map(function (item) {
        if (item.category === 'static_tag') {
          staticTagsId.push(item.idStr);
        } else {
          if (item.category === 'rule_tag') {
            ruleIds.push(item.ruleId);
          }
          dynamicTagsId.push(item.idStr);
        }
        return {
          label: item.name,
          value: item.name,
          ruleInfo: null,
          count: 0,
          ...item,
        };
      });
      dispatch({ type: RECEIVE_TAGS, data: allTags });
      dispatch({ type: TAGS_COUNT, data: data.records });
      ResourceService.checkAccess(ShareButton.SHARE_TYPES.TAGS, data.rows.map(data => data.name))
        .then(data => {
          dispatch({ type: TAGS_ACCESS, data: data });
        });
      dispatch(getCustomerCountByTags(dynamicTagsId, 'dynamic'));
      dispatch(getCustomerCountByTags(staticTagsId, 'static'));
      dispatch(getRuleByIds(ruleIds));
    });
  };
}

export function getCustomerCountByTags(tagIds, type) {
  return (dispatch, getState) => {
    if (tagIds.length > 0 && getState().tags) {
      TagService.getCustomerCountByTags(tagIds, type).then((map) => {
        var tags = getState().tags.slice();
        tags.forEach((x) => {
          if (map[x.idStr]) {
            x.count = map[x.idStr];
          }
        });
        dispatch({ type: RECEIVE_TAGS, data: tags });
      });
    }
  };
}

export function getRuleByIds(ruleIds) {
  return (dispatch, getState) => {
    if (ruleIds.length > 0) {
      TagService.getRuleByIds(ruleIds).then((ruleList) => {
        if (getState().tags) {
          var tags = getState().tags.slice();
        }
        tags.forEach((tag) => {
          const rule = ruleList[tag.ruleId];
          if (rule) {
            tag.ruleInfo = rule;
          }
        });
        dispatch({ type: RECEIVE_TAGS, data: tags });
      });
    }
  };
}

export function rename_tag(tag_id, new_name) {
  return (dispatch) => {
    TagService.update(tag_id, { name: new_name })
      .done(function (data) {
        dispatch(tag_name_changed(tag_id, new_name));
        message.success('重命名成功');
      })
      .fail(function (res) {
        if (res.responseText.indexOf('the tag is already exist') > 0) {
          message.warning('标签名已经存在');
        } else {
          message.error('重命名失败');
        }
      });
  };
}

export function tag_merge(fromTag, toTag) {
  return (dispatch, getState) => {
    TagService.merge_tag(fromTag, toTag)
      .done(function (data) {
        message.success('合并成功');
        dispatch(selected_tags([]));
        dispatch(refreshTags());
      })
      .fail(function (data) {
        message.error('合并失败,请稍后重试');
      });
  };
}

export function create_group(name, parentKey) {
  return (dispatch) => {
    TagService.create_dimension(name, parentKey).then(function (dimension) {
      if (dimension.error) {
        if (dimension.error.message === 'name already exist') {
          message.error('存在相同的名称');
        } else {
          message.error('创建失败');
        }
      } else {
        dispatch(fetch_all_dimensions());
        message.success('成功创建分组');
      }
    });
  };
}

export function batch_create_group(data) {
  return (dispatch) => {
    const reqs = data.map((name) => TagService.create_dimension(name, 'all'));
    Promise.all(reqs).then(function (dimension) {
      dimension.map((res) => {
        if (res.error) {
          message.error('分组创建失败');
        }
      });
      message.success('成功创建分组'); //后端数据返回有延迟
    });
  };
}

export function rename_group(id, name) {
  return (dispatch) => {
    TagService.rename_dimension(id, name).done(function (res) {
      if (res.error && res.error.message === 'name_already_exist') {
        message.error('存在相同的名称');
      } else {
        message.success('重命名成功');
        dispatch(dimension_renamed({ id: res.id, name: res.name }));
      }
    });
  };
}

export function setSingleChoice(id, flag) {
  return (dispatch, getState) => {
    TagService.setSingleChoise(id, flag).done((res) => {
      const dimension = Object.assign(getState().selected_dimension, {
        isSingleChoice: res.isSingleChoice,
      });
      dispatch(selected_dimension(dimension));
      dispatch(dimension_renamed({ id: res.id, isSingleChoice: res.isSingleChoice }));
      dispatch(set_loading(false));
    });
  };
}

export function delete_group(id) {
  return (dispatch) => {
    TagService.delete_dimension(id).done(function (res) {
      if (res && res.error) {
        if (res.error.message === 'exist_tags') {
          message.warning('当前分组包含标签，不允许删除，请将标签移动到其它分组后再删除');
        } else {
          message.error('删除失败');
        }
      } else {
        message.success('删除成功');
        dispatch(fetch_all_dimensions());
        dispatch(set_tags_sortable(false));
        dispatch(selected_dimension({ dimensionKey: 'all', children: [] }));
        dispatch(fetch_tags());
      }
    });
  };
}

export function move_tages_to_group(tag_ids, dimensionKey) {
  return (dispatch, getState) => {
    TagService.move_tags_to_dimension(tag_ids, dimensionKey).done(function (data) {
      dispatch(tags_group_changed(tag_ids, dimensionKey, getState().selected_dimension));
      message.success('移到分组成功');
      dispatch(selected_tags([]));
    });
  };
}

export function pollingTask(id) {
  return (dispatch, getState) => {
    list.getBatchTask(id).then((json) => {
      if (json.status === 'finished') {
        dispatch({ type: UPDATE_TAGINGDIALOG, data: { status: 2, result: json } });
      } else if (json.status === 'failed') {
        dispatch({ type: UPDATE_TAGINGDIALOG, data: { status: 3, result: json } });
      } else {
        setTimeout(() => pollingTask(id)(dispatch, getState), 5000);
      }
    });
  };
}

export function add_customer_tags_batch(listId, tags) {
  return (dispatch, getState) => {
    TagService.addTagsForList(listId, { tags }).done((d) => dispatch(pollingTask(d.id)));
    dispatch({ type: UPDATE_TAGINGDIALOG, data: { status: 1, result: {} } });
  };
}

export function add_customer_tags_batch_for_criteria(criteria, tags) {
  return (dispatch, getState) => {
    TagService.addTagsForCriteria(criteria, { tags }).done((d) => dispatch(pollingTask(d.id)));
    dispatch({ type: UPDATE_TAGINGDIALOG, data: { status: 1, result: {} } });
  };
}

export function remove_customer_tags_batch(listId, tags) {
  return (dispatch, getState) => {
    TagService.removeTagsForList(listId, { tags }).done((d) => dispatch(pollingTask(d.id)));
    dispatch({ type: UPDATE_TAGINGDIALOG, data: { status: 1, result: {} } });
  };
}

export function remove_customer_tags_batch_for_criteria(criteria, tags) {
  return (dispatch, getState) => {
    TagService.removeTagsForCriteria(criteria, { tags }).done((d) => dispatch(pollingTask(d.id)));
    dispatch({ type: UPDATE_TAGINGDIALOG, data: { status: 1, result: {} } });
  };
}

export function delete_tags(tag_ids, query) {
  return (dispatch, getState) => {
    TagService.delete_tags(tag_ids).done(function (data) {
      if (data.error) {
        return message.error('删除失败');
      }
      var tags = getState().tags;
      var fail_tags = [];
      tags.forEach((tag) => {
        if (tag_ids.indexOf(tag.idStr) > -1) {
          if (data[tag.idStr].status === 'failed') {
            fail_tags.push(tag.label);
          }
        }
      });
      if (fail_tags.length > 0) {
        message.error(`'模型标签: ${fail_tags.join(',')} 已被客户使用，不能删除！`);
      } else {
        message.success('删除成功');
      }
      const { dimension, page, q, sidx, sord, filterType, valueAble } = query || {};
      dispatch(fetch_tags(dimension, page, q, sidx, sord, filterType, valueAble));
      dispatch(selected_tags([]));
    });
  };
}

export function set_tag_sequence(data) {
  return (dispatch, getState) => {
    TagService.set_tag_sequence(data).then(() => {
      dispatch(refreshTags());
    });
  };
}

export function set_loading(loading) {
  return {
    type: SET_LOADING,
    loading: loading,
  };
}

export function removeTagRule(tagId) {
  return (dispatch, getState) => {
    TagService.removeTagRule(tagId).then((data) => {
      message.success('移除标签规则成功！');
      dispatch(refreshTags());
    });
  };
}

export function refreshTags() {
  return (dispatch, getState) => {
    const dimension = getState().selected_dimension.dimensionKey;
    dispatch(fetch_tags(dimension));
  };
}

export function dimensionDragTo(data) {
  return (dispatch, getState) => {
    TagService.dimensionDragTo(data)
      .done((result) => {
        dispatch(fetch_all_dimensions());
      })
      .fail(() => {
        message.error('分组移动失败');
      });
  };
}

export function getDeal() {
  return (dispatch) => {
    MetaService.order.getDeal().then((res) => {
      dispatch({
        type: GET_DEAL,
        data: res.rows,
      });
    });
  };
}

export function getContentTagGroup() {
  return (dispatch) => {
    TagService.contentTagGroup.list().then((res) => {
      dispatch({
        type: GET_CONTENT_DIMENSIONS,
        data: res.map((d) => {
          d.label = d.name;
          return d;
        }),
      });
    });
  };
}

export function getContentTags() {
  return (dispatch) => {
    TagService.contentTag.query(null, 1, 9999).then((res) => {
      dispatch({
        type: GET_CONTENT_TAGS,
        data: res.rows,
      });
    });
  };
}
