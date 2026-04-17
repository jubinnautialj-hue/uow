import React, { useState,useEffect } from 'react';
import './Preview.less';
import { Form, Radio, Select } from 'antd';
import { PUSH_TYPES } from '../constants/index';
import MmsService from "../services/mms";
const FormItem = Form.Item;
export default function SubmitInfo(props) {
    const [vinsListOptions, setVinsListOptions] = useState([]);
    const [sendType, setSendType] = useState('');
    const [vinsListId, setVinsListId] = useState('');
    const [vinsListName, setVinsListName] = useState('');
    const getVinsList = () => {
        MmsService.getGoodList().then((res) => {
            const groupMap = {};
            let vinsList = [];
            vinsList.concat(res.rows).map(r => {
                if (!groupMap[r.id]) {
                    groupMap[r.id] = r;
                    vinsList.push(r);
                }
            });
            setVinsListOptions(() => vinsList.map(item => <Option key={item.id}>{item.name}</Option>));
        });
    }
    const updateVinsList = (vinsListId, vinsOptions) => {
        setVinsListId(vinsListId);
        setVinsListName(vinsOptions.props.children);
        props.updateVinsListType(vinsListId);
        props.updateVinsListName(vinsOptions.props.children);
    };

    useEffect(() => {
        getVinsList();
    }, []);
    const { name } = props.record;
    const formItemLayout = { labelCol: { span: 6 }, wrapperCol: { span: 14 } };
    return <div className="push-submit">
        <Form layout="horizontal">
            <FormItem label="Message name" {...formItemLayout}>
                {name}
            </FormItem>
            <FormItem label="Send type" {...formItemLayout}>
                <Radio.Group
                value={sendType}
                onChange={e => {
                    props.updateSendType(e.target.value);
                    setSendType(e.target.value);
                    setVinsListId('');
                    setVinsListName('');
                    props.updateVinsListType('');
                    props.updateVinsListName('');
                }}
                >
                    {
                        PUSH_TYPES.map(item => <Radio value={item.value}>{item.name}</Radio>)
                    }
                </Radio.Group>
            </FormItem>
            <FormItem {...formItemLayout} required label="VINS">
                <Select
                    value={String(vinsListId) || null}
                    showSearch
                    disabled={sendType === 'flow'}
                    // onSearch={onSearchGroup}
                    placeholder=""
                    notFoundContent="Not Found"
                    optionFilterProp="children"
                    // filterOption={(input, option) =>
                    //     option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
                    // }
                onChange={updateVinsList}
                >
                    {vinsListOptions}
                </Select>
            </FormItem>
        </Form>
    </div>
}
