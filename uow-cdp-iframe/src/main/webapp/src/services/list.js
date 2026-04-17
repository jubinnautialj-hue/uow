
import $ from 'jquery';
const bastUrl = "/dynamic/uow-mms";
// const utils = require('@convertlab/ui-common').service.utils;
const replaceIdStr = (data, key) => {
  const replaceStr = (d) => {
    if (Array.isArray(key)) {
      for (let i = 0; i < key.length; i++) {
        if (d[key[i] + 'Str']) {
          d[key[i]] = d[key[i] + 'Str'];
        }
      }
      return d;
    } else if (d[key + 'Str']) {
      d[key] = d[key + 'Str'];
    }
    return d;
  };

  const replaceAll = (d) => {
    if (Array.isArray(d)) {
      d.map(replaceStr);
    } else {
      replaceStr(d);
    }
  };

  if (typeof data === 'object') {
    let array = data;
    if (Array.isArray(data.rows)) {
      array = data.rows;
    } else if (Array.isArray(data.records)) {
      array = data.records;
    }

    replaceAll(array);
    return data;
  } else {
    return data;
  }
};
const formatId = (id) => id === 'ALL' ? -1 : (id === 'NONE' ? 0 : parseInt(id));

export default {
  list: (type) => {
    return $.ajax({
      url: `/folder/list?type=${type}`,
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  },

  create: (name, parent, type) => {
    parent = formatId(parent);
    return $.ajax({
      url: `/folder/create`,
      type: 'POST',
      data: JSON.stringify({
        name: name,
        type: type,
        parent: parent == -1 ? 0 : parent
      }),
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  },

  update: (data) => {
    const { id, name, type, parent } = data;
    return $.ajax({
      url: `/folder/update`,
      type: 'POST',
      data: JSON.stringify({
        name: name,
        type: type,
        parent: formatId(parent),
        id: formatId(id)
      }),
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  },

  moveTo: (folderId, contentIds, type) => {
    return $.ajax({
      url: `/folder/addToFolder`,
      type: 'POST',
      data: JSON.stringify({
        folderId: formatId(folderId),
        contents: contentIds,
        type: type,
      }),
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  },

  remove: (id) => {
    return $.ajax({
      url: `/folder/remove?id=${formatId(id)}`,
      type: 'DELETE',
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  },

  getFolderId: (type, contentId) => {
    return $.ajax({
      url: `/folder/queryFolderIdByTypeAndContent?type=${type}&contentId=${contentId}`,
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  },

  /* @param q
  * @param page
  * @param rows
  * @param sidx
  * @param sord
  * @returns {JQueryPromise<any>}
  */
  getGroupList: (q, page, rows, sidx, sord) => {
    var data = {
      page: page || 1,
      rows: rows || 20,
      sidx: sidx || 'dateCreated',
      sord: sord || 'desc',
      _search: false,
    };
    if (q) {
      data._search = true;
      $.extend(data, q);
    }
    return $.ajax({
      url: '/dynamic/uow-cdp-iframe/lists',
      type: 'POST',
      data: JSON.stringify(data),
      headers: {
        Accept: 'application/json',
        'Content-Type': 'application/json;charset=UTF-8',
      },
    })
      .then(function (json) {
        return replaceIdStr(json, 'id');
      })
      .fail(function (err) {
        console.log('fail');
      });
  },

  getGroupListByFolder: function (q, page, rows, sidx, sord) {
    if (!q.op && !q.ids) {
      console.log('不需要传ids来查询的话，请使用query方法(get请求)');
      return;
    }

    const data = {
      page: page || 1,
      rows: rows || 20,
      sidx: sidx || 'dateCreated',
      sord: sord || 'desc',
      _search: false,
    };

    if (q) {
      if ((!q.ids || q.ids.length == 0) && q.op != 'NOT_IN') {
        return $.ajax().then(() => ({ rows: [] }));
      }

      data._search = true;
      $.extend(data, q);
    }

    // const finalData = {};
    // finalData.ids = data.ids;
    // finalData.op = data.op;
    // delete data.ids;
    // delete data.op;

    return $.ajax({
      url:
        '/dynamic/uow-cdp-iframe/queryByFolder',
        // Object.keys(data)
        //   .map((key) => `${key}=${data[key]}`)
        //   .join('&'),
      type: 'POST',
      data: JSON.stringify(data),
      contentType: 'application/json;charset=UTF-8',
    }).then((data) => {
      return replaceIdStr(data, 'id');
    });
  },

  /**
     * @description 获取群组详情
     */
  getGroupDetail: (id) => {
  return $.ajax({
    url: `/dynamic/uow-cdp-iframe/lists/${id}`,
    type: 'GET'
  });
},
  /**
     * @description 修改群组
     */
  upDateGroupDetail: (data, id) => {
  return $.ajax({
    url: `/dynamic/uow-cdp-iframe/updateMapping/${id}`,
    type: 'PUT',
    data: JSON.stringify(data),
    headers: {
      Accept: 'application/json',
      'Content-Type': 'application/json;charset=UTF-8',
    },
  });
},

createCdpGroup: (data) => {
  return $.ajax({
    url:`/dynamic/uow-cdp-iframe/groupSave`,
    type: 'POST',
    data: JSON.stringify(data),
    contentType: 'application/json;charset=UTF-8'
  });
},
// 获取cdp需要的签名等信息
getCdpSign: () => {
  return $.ajax({
    url: `/dynamic/uow-cdp-iframe/sign`,
    type: 'GET'
  });
},
// 删除cdp群组接口
deleteCdpGroup: (data) => {
  return $.ajax({
    url:`/dynamic/uow-cdp-iframe/deleteList`,
    type: 'POST',
    data: JSON.stringify(data),
    contentType: 'application/json;charset=UTF-8'
  });
},

// 启用/停止cdp群组接口
updateCdpGroupExecuteStatus: (data) => {
  return $.ajax({
    url:`/dynamic/uow-cdp-iframe/updateSegmentExecuteStatus`,
    type: 'POST',
    data: JSON.stringify(data),
    contentType: 'application/json;charset=UTF-8'
  });
}
}
