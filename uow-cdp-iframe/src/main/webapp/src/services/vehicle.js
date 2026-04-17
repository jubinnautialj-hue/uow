
import $ from 'jquery';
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
  /**
     * @description 获取群组列表
     * @param { page: string, rows: bol, needTotal:bol, q: string }
     */
   getList: (data) => {
    // get({
    //     url: '/goods/list',
    //     data,
        let url = '/dynamic/uow-cdp-iframe/goods/list';
        return $.ajax({
            url: url,
            type: 'GET',
            data: data,
            headers: {
              Accept: "application/json",
              "Content-Type": "application/json;charset=UTF-8"
            }
          });
    },
  /**
     * @description 根据分组获取在用商品群组列表
     * @param {ids:array, op:'NOT_IN|'IN'} data
     */
   getListByFolder: (urlData = {}, data) => {
    let url = '/dynamic/uow-cdp-iframe/goods/list/queryByFolder';
    // Object.keys(urlData).map((key) => {
    //   url += `${key}=${urlData[key]}&`;
    // });
    // url = url.slice(0, url.length - 1);
    return $.ajax({
        url: url,
        type: 'POST',
        data: JSON.stringify(Object.assign({}, data, urlData)),
        headers: {
          "Content-Type": "application/json;charset=UTF-8"
        }
      });
  },
  /**
   * @description 获取车辆群组详情
  */
  getGroupDetail: (id) => {
  return $.ajax({
    url: `/dynamic/uow-cdp-iframe/goods/list/${id}`,
    type: 'GET'
  });
},
// todo 待替换为车辆群组
createCdpGroup: (data) => {
  return $.ajax({
    url:`/dynamic/uow-cdp-iframe/goods/list/save`,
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
}
}
