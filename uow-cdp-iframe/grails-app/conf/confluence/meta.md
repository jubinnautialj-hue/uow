## Meta

### 1、新建属性 cn-beijing.10.85.26.98

### URL POST http://10.76.242.93:18009/meta/addAttr

```shell
curl -XPOST -H 'x_tenant_id: 2' -H "Content-type: application/json" 'http://10.76.242.93:18009/meta/addAttr' -d '
{
  "label": "测试属性",
  "type": "Text",
  "category": "customer",
  "used": true,
  "isAttr": true,
  "inListOption": true,
  "inDetailView": true,
  "inForm": true,
  "isDropdown": true,
  "regular": true,
  "editable": true,
  "dimension": true,
  "exportable": true,
  "filterable": true
}
'
```

### 2、删除属性 cn-beijing.10.85.26.98

### URL POST http://10.76.242.93:18009/meta/deleteAttr

```shell
curl -XPOST -H 'x_tenant_id: 2' -H "Content-type: application/json" 'http://10.76.242.93:18009/meta/deleteAttr' -d '{"name": "attr33"}'
```

```json
{
  "name": "attr33"
}
```