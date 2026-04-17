## CDP 静态群组

### 1、智能群组

### URL POST http://10.76.244.45:8096/lists

```shell
curl -XPOST -H 'x_tenant_id: 2' -H "Content-type: application/json" 'http://10.76.244.45:8096/lists' -d '
{
  "name": "智能群组接口测试",
  "isStatic": false,
  "description": "智能群组接口测试-描述",
  "intervalType": "manual",
  "intervalDescription": "手动",
  "filters": {
    "version": 2,
    "logicalOperator": "",
    "subFilters": []
  }
}
'
```

### 2、静态群组

### URL POST http://10.76.244.45:8096/lists

```shell
curl -XPOST -H 'x_tenant_id: 2' -H "Content-type: application/json" 'http://10.76.244.45:8096/lists' -d '
{
  "name": "静态群组接口测试",
  "description": "静态群组接口测试-描述"
}
'
```

### 示例

```json
{
  "name": "智能群组接口测试",
  "isStatic": false,
  "rows": 20,
  "description": "智能群组接口测试-描述",
  "intervalType": "manual",
  "intervalDescription": "手动",
  "filters": {
    "version": 2,
    "logicalOperator": "and",
    "subFilters": [
      {
        "logicalOperator": "and",
        "conditions": [
          {
            "category": "customer",
            "property": "id",
            "parameter": {
              "operator": "equal",
              "value": "781692938303346688"
            },
            "property_type": "Integer",
            "constraint": {},
            "to_string": "客户属性-客户ID → 等于 → 781692938303346688",
            "description": {
              "property": "客户属性-客户ID",
              "value": "等于 → 781692938303346688",
              "constraint": {
                "descStr": "",
                "descArr": []
              }
            }
          }
        ]
      }
    ]
  }
}

```

### 3、根据listId 分页获取customerId

### cdhadaptor: 10.76.242.15    cn-beijing.10.85.49.5

### STG URL GET http://10.76.242.15:18020/listMembers/getCustomerIdsByListId?x_tenant_id=1&listId=962209049456181248rows=10&startId=0

```shell
curl -XGET -H "Content-type: application/json" 'http://10.76.242.15:18020/listMembers/getCustomerIdsByListId?x_tenant_id=1&listId=962209049456181248rows=10&startId=0'
```

### topic  submit_spark_job

```json
{
  "jobName": "spark-tagging-batch",
  "jarName": "spark-tagging",
  "upstream": "eventjob",
  "data": {
    "deleteListMemberTopic": "delete_list_member",
    "tenantId": 26,
    "isBatchProcess": false,
    "topic": "tagging-data",
    "type": "delete_list",
    "definitionType": "static",
    "taskId": 2644379,
    "definitionId": 962831607524329472
  },
  "replica": 5,
  "requestId": "32e758659640ecd81a20f987f193e0c2",
  "tenantId": 26,
  "type": "start"
}
```