const getCascadeData = (props) => {
    const {
      targetId,
      groupId,
      groupList,
      itemList,
      hasUnlimited = true,
      keepGroupAll,
      labelKey = 'label',
      parentId = 'parent',
      allKey = 0,
      groupOnly,
    } = props;
    let parentMap = props.parentMap;
    let cascadeOptions = props.cascadeOptions;
  
    if (!parentMap) {
      if (!groupList) {
        return { cascadeValue: [], cascadeOptions: [] };
      }
  
      const data = [],
        dataMap = {};
      parentMap = {};
  
      groupList.map((item) => {
        const node = {
          ...item,
          value: item.id,
          label: item.name,
          [parentId]: item[parentId],
        };
  
        data.push(node);
        parentMap[node.value] = node[parentId];
        dataMap[node.value] = node;
  
        item.contents.map((id) => {
          const childItem = itemList.find((x) => x.id == id);
  
          if (childItem) {
            // for itemList is groupList situation, childItem will already has parentId
            const parentValue = childItem[parentId] || item.id;
            parentMap[childItem.id] = parentValue;
  
            if (groupOnly && !childItem.contents) {
              return;
            }
  
            const node = {
              ...childItem,
              value: childItem.id,
              [parentId]: parentValue,
              label: childItem[labelKey],
            };
            data.push(node);
            dataMap[node.value] = node;
          }
        });
      });
  
      const generateNodes = (items, parentKey) => {
        const nodes = [];
        items.forEach((item) => {
          if (item[parentId] === parentKey) {
            item.children = generateNodes(items, item.value);
            nodes.push(item);
          }
        });
        return nodes;
      };
  
      const allData = {};
      allData.children = generateNodes(data, allKey);
      dataMap[allKey] = allData;
  
      const formatOptions = (nodes) => {
        nodes.map((node) => {
          if (node.children && node.children.length > 0) {
            formatOptions(node.children);
            if (node.children.length === 0) {
              dataMap[node[parentId]].children = dataMap[node[parentId]].children.filter(
                (data) => data.value !== node.value,
              );
            }
  
            if (hasUnlimited) {
              node.children.unshift({
                label: '--不限--',
                value: '',
              });
            }
          } else {
            delete node.children;
          }
        });
      };
  
      formatOptions(allData.children);
  
      const all = {
        label: '全部',
        value: '',
        children: itemList.map((o) => ({
          ...o,
          label: o[labelKey],
          value: o.value === undefined ? o.id : o.value,
        })),
      };
  
      if (groupOnly) {
        delete all.children;
      }
  
      allData.children.unshift(all);
      cascadeOptions = allData.children;
    }
  
    const cascadeValue = [];
    if (targetId !== undefined) {
      cascadeValue.push(targetId);
  
      if (!targetId) {
        cascadeValue.unshift(groupId || '');
      }
  
      if (parentMap[cascadeValue[0]]) {
        cascadeValue.unshift(parentMap[cascadeValue[0]]);
      }
  
      while (parentMap[cascadeValue[0]] && parentMap[cascadeValue[0]] !== cascadeValue[0]) {
        cascadeValue.unshift(parentMap[cascadeValue[0]]);
      }
  
      if (groupId === '' && keepGroupAll && cascadeValue.length === 2) {
        // 可以使用 【全部/xxx】
        cascadeValue[0] = '';
      }
    }
  
    return { cascadeValue, cascadeOptions, parentMap };
  };

  export default { getCascadeData };