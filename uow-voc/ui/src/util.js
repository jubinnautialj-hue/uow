 export const getJsonFromArr = arr => {
    let extras = {};
    let keys = [];
    arr.forEach(e => {
      if (e[0].trim() !== '' && (e[1].trim() !== '' || (e[2] && e[2].trim() !== ''))) {
        if (keys.indexOf(e[0]) === -1) {
          keys.push(e[0]);
          extras[e[0]] = e.length === 2 ? e[1] : e[1] + e[2];
        }
      }
    });
    return keys.length > 0 ? JSON.stringify(extras) : '';
  };

