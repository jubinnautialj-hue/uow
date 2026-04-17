import $ from 'jquery';

const baseUrl = "/dynamic/uow-voc/dynamic"
const Service = {
  
  getListTypes: () => {
    return $.ajax({
      url: `${baseUrl}/ssc/list-types`,
      type: 'GET'
    });
  },

  getActiveListTypes: () => {
    return $.ajax({
      url: `${baseUrl}/ssc/activity-list-types`,
      type: 'GET'
    });
  },

  getAvailibleList: (type, name, activityType, brand) => {
    return $.ajax({
      url: `${baseUrl}/ssc/protected-list`,
      type: 'POST',
      contentType: 'application/json',
      data: JSON.stringify({
        type: type,
        page: 1,
        rows: 100,
        name: name,
        activityType: activityType,
        brand: brand
      }),
    });
  }
}

export default Service;
