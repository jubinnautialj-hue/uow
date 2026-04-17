var {
  get: Mget,
  post: Mpost,
  put: Mput,
  del: Mdel,
} = require('@convertlab/ui-common').service.apiUtility;

const get = (path, data = {}) => {
  return new Promise((resolve, reject) => {
    Mget({ path, data })
      .then((res) => resolve({ data: res }))
      .catch((error) => reject(error));
  });
};

const post = (path, data = {}) => {
  return new Promise((resolve, reject) => {
    Mpost({ path, data })
      .then((res) => resolve({ data: res }))
      .catch((error) => reject(error));
  });
};

const put = (path, data = {}) => {
  return new Promise((resolve, reject) => {
    Mput({ path, data })
      .then((res) => resolve({ data: res }))
      .catch((error) => reject(error));
  });
};

const del = (path, data = {}) => {
  return new Promise((resolve, reject) => {
    Mdel({ path, data })
      .then((res) => resolve({ data: res }))
      .catch((error) => reject(error));
  });
};

const apiGetDraftRule = () => {
  return get(`/customerScoreRule/getDraftRule`);
};

const apiGetRecordList = () => {
  return get('/customerScoreRule');
};

const apiGetRecord = (id) => {
  return get(`/customerScoreRule/${id}`);
};

const apiPostRecord = (params) => {
  return post(`/customerScoreRule`, params);
};

const apiPutRecord = (params) => {
  return put(`/customerScoreRule/${params.id}`, params);
};

const apiDeleteRecord = (id) => {
  return del(`/customerScoreRule/${id}`);
};

const apiApplyRecord = (id) => {
  return post(`/customerScoreRule/${id}/apply`);
};

export {
  apiGetDraftRule,
  apiGetRecordList,
  apiGetRecord,
  apiPostRecord,
  apiPutRecord,
  apiDeleteRecord,
  apiApplyRecord,
};
