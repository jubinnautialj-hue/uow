import $ from 'jquery';

export default {
  getCustomerProp: () => {
    return $.ajax({
      url: `/meta/customer`,
      headers: {
        Accept: "application/json",
        "Content-Type": "application/json;charset=UTF-8"
      }
    });
  }
};
