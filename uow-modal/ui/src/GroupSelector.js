// 从dmhub-ui:/src/sms/components/groupInfo/CustomerGroupSelector.js抄过来修改

import { Select } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import React, { useEffect, useState } from 'react';
const ListService = service.meta.list;

export default function CustomerGroupSelector({
  value,
  onChange,
  count,
  onCountChange,
  contentType,
  customizeGroups,
  customizeDesc,
  ...props
}) {
  const [groups, setGroups] = useState([]);
  const [loading, setLoading] = useState(true);
  const [query, setQuery] = useState();
  async function getGroups(query) {
    setLoading(true);
    const { rows } = await ListService.query({ q: query }, 1, 9999);

    // if (value && !rows.find((r) => r.id == value)) {
    //   const group = await ListService.get(value);
    //   rows.unshift(group);
    // }

    if (customizeGroups) {
      setGroups(customizeGroups(rows));
    } else {
      setGroups(rows);
    }
    setLoading(false);
  }

  function onGroupChange(groupId, node) {
    onChange(groupId, node);
  }
  useEffect(() => {
    const timeout = setTimeout(() => {
      getGroups(query);
    }, 200);
    return () => clearTimeout(timeout);
  }, [query]);

  return (
    <>
      <Select
        style={{ maxWidth: 500 }}
        allowClear
        showSearch
        value={value}
        disabled={props.isDisabled}
        onChange={onGroupChange}
        onSearch={setQuery}
        optionFilterProp="children"
		loading={loading}
		mode="multiple"
        {...props}
      >
        {groups.map(({ id, ...data }) => (
          <Select.Option value={id} title={data.name} data={data}>
            {data.name}
          </Select.Option>
        ))}
      </Select>
    </>
  );
}
