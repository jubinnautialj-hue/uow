## cdp_ifc

### Response
```json
{
    "code":"0",
    "msg":"成功",
    "data":[
        {
            "level":null,
            "displayName":"姓",
            "idname":"lastname",
            "type":"text"
        },
        {
            "level":null,
            "displayName":"日期属性",
            "idname":"date_attr",
            "type":"date"
        },
        {
            "level":null,
            "displayName":"称谓",
            "idname":"first_name",
            "type":"enum",
            "value":[
    
            ]
        },
        {
            "level":null,
            "displayName":"电话",
            "idname":"mobilenumber",
            "type":"text"
        },
        {
            "level":null,
            "displayName":"数值属性",
            "idname":"number_attr",
            "type":"number"
        },
        {
            "level":null,
            "displayName":"文本属性",
            "idname":"text_attr",
            "type":"text"
        }
    ],
    "timestamp":1615948887349
}
```

### getCustomerAttrMapping cdp-uow AttributeMapping
### http://localhost:18023/sso/getAttrMapping
### Request
```json
[
    {
        "level":null,
        "displayName":"姓",
        "idname":"lastname",
        "type":"text"
    },
    {
        "level":null,
        "displayName":"日期属性",
        "idname":"date_attr",
        "type":"date"
    },
    {
        "level":null,
        "displayName":"称谓",
        "idname":"first_name",
        "type":"enum",
        "value":[
    
        ]
    },
    {
        "level":null,
        "displayName":"电话",
        "idname":"mobilenumber",
        "type":"text"
    },
    {
        "level":null,
        "displayName":"数值属性",
        "idname":"number_attr",
        "type":"number"
    },
    {
        "level":null,
        "displayName":"文本属性",
        "idname":"text_attr",
        "type":"text"
    }
]
```
### Response

```json
[
    {
        "level": null,
        "displayName": "姓",
        "idname": "name",
        "type": "text"
    },
    {
        "level": null,
        "displayName": "日期属性",
        "idname": "brithday",
        "type": "date"
    },
    {
        "level": null,
        "displayName": "称谓",
        "idname": "first_name",
        "type": "enum",
        "value": []
    },
    {
        "level": null,
        "displayName": "电话",
        "idname": "mobilenumber",
        "type": "text"
    },
    {
        "level": null,
        "displayName": "数值属性",
        "idname": "number_attr",
        "type": "number"
    },
    {
        "level": null,
        "displayName": "文本属性",
        "idname": "text_attr",
        "type": "text"
    }
]
```