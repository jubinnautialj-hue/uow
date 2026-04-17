import React, { Component } from 'react';
import { Input, Select, Switch, DatePicker, Upload, Form, message, Modal } from '@convertlab/c-design';
import { LoadingOutlined, PlusOutlined } from '@ant-design/icons';
import Context from './Context';
import moment from 'moment';
import { UPLOAD_IMG_MAX_SIZE, CAMPAIGN_TYPES } from '../constants/index';
import MmsService from '../services/mms';
import './Settings.less';
var MarketService = require('@convertlab/ui-common').service.market.index;
var CustomerPropsDialog = require('@convertlab/ui-common').dialog.CustomerPropsDialog;


const formItemLayout = { labelCol: { span: 6 }, wrapperCol: { span: 14 } };
const FormItem = Form.Item;

const PluginMetaExample = {
    channel: {
        provider: 'getui',
        appId: '',
        masterSecret: '',
    },
    broadcastSetting: {
        url: '',
        authType: 'none|default|aliapp',
        appId: '',
        appSecret: '',
    },
    ui: [
        {
            name: 'sty',
            label: '标题',
            type: 'string',
            displayType: 'input',
            value: '',
        },
        {
            name: 'style',
            label: '展示样式',
            type: 'string',
            displayType: 'radio',
            options: [
                { key: 'getui', label: '个推默认' },
                { key: 'android', label: '安卓原生' },
            ],
            value: 'getui',
        },
        {
            name: 'isOffline',
            label: '支持离线推送',
            type: 'bool',
            displayType: 'switch',
            value: false,
        },
        {
            name: 'offlineExpireTime',
            label: '离线存储时长(小时)',
            value: 24,
            type: 'number',
            min: 1,
            max: 72,
            description: '该时间段内上线过的客户均可收到通知(0-72小时内的正整数)',
            dependsOn: [
                {
                    key: 'isOffline',
                    value: true,
                },
            ],
        },
        {
            name: 'remindingType',
            label: '提醒方式',
            type: 'array',
            displayType: 'checkbox',
            options: [
                {
                    key: 'ring',
                    label: '响铃',
                },
                {
                    key: 'vibrate',
                    label: '震动',
                },
            ],
        },
    ],
};

class Settings extends Component {
    static contextType = Context;

    constructor(props, Context) {
        super(props, Context);
        this.state = {
            loadingCustomerProp: false,
            customerPropList: [],
            showPropsSettingDialog: false,
            currentIndex: '',
            dialog: null,
            pluginMetaData: {},
            imgLoading: false, // 图片上传状态
            showAll: false, // 展示更多
            hasExtra: false, // 是否有其他信息
            extras: [['', '']],
            previewVisible: false,
            previewImage: '',
            previewTitle: '',
            groups: [],
            endOpen: false
        };
    }

    componentDidMount() {
        this.onSearchGroup();
        this.getCampaignList();
        this.setPluginMetaDefaultValue();
    }

    getCampaignList = async () => {
        this.setState({ loadingCampaign: true });
        try {
            var res = await MarketService.getList({ rows: 9999 });
            if (res.rows.length) {
                this.setState({ campaignList: res.rows });
            }
        } finally {
            this.setState({ loadingCampaign: false });
        }
    }

    onChangeCampaign = (value, option) => {
        const { props: { data = {} } } = (option || { props: {} });
        const title = this.state.campaignList.filter(item => item.uuid === value)[0].title;
        this.context.state.data.campaignTitle = title;
        this.context.state.data.uuid = value;
        this.context.setState(this.context.state);
    }


    closeDialog = () => this.setState({ dialog: null });

    renderDialog = () => {
        const { dialog } = this.state;

        switch (dialog.type) {
            case 'CustomerPropsDialog':
                return <CustomerPropsDialog {...dialog.args} onClose={this.closeDialog} />;
        }
    };

    getBase64(img, callback) {
        const reader = new FileReader();
        reader.addEventListener('load', () => callback(reader.result));
        reader.readAsDataURL(img);
    }

    checkImageWH = (file, width, height) => {
        return new Promise(function (resolve, reject) {
            let filereader = new FileReader();
            filereader.onload = e => {
                let src = e.target.result;
                const image = new Image();
                image.onload = function () {
                    if (width && this.width / this.height !== width / height) {
                        message.error('Image size does not meet the requirements, please modify and re-upload');
                        reject();
                    } else {
                        resolve();
                    }
                }
                image.onerror = reject;
                image.src = src;
            }
            filereader.readAsDataURL(file);
        })

    }


    async beforeUpload(file) {
        const isJpgFromMime = await this.getFileMimeType(file);
        const isJpgFromName = file.name.endsWith('jpg') || file.name.endsWith('jpeg') || file.name.endsWith('JPG') || file.name.endsWith('JPEG');
        const isJpg = file.type === 'image/jpeg' || file.type === 'image/jpg';
        if (!isJpg || !isJpgFromName || !isJpgFromMime) {
            message.error('Image must be JPG filetype');
            return false;
        }
        const isLtMaxSize = file.size / 1000 <= UPLOAD_IMG_MAX_SIZE;
        if (!isLtMaxSize) {
            message.error(`Image must smaller than ${UPLOAD_IMG_MAX_SIZE} KB!`);
            return false;
        }
        return isJpg && isLtMaxSize && this.checkImageWH(file, 540, 477);
    }

    handlePreview = async file => {
        if (!file.url && !file.preview) {
            file.preview = await getBase64(file.originFileObj);
        }

        this.setState({
            previewImage: file.url || file.preview,
            previewVisible: true,
            previewTitle: file.name || file.url.substring(file.url.lastIndexOf('/') + 1),
        });
    };

    handleCancel = () => this.setState({ previewVisible: false });

    handleChange = async (info) => {
        const file = info.file;
        console.log(info, 'file info');
        const isJpgFromMime = await this.getFileMimeType(file.originFileObj);
        const hasNoJpg = file.type !== 'image/jpeg' && file.type !== 'image/jpg';
        const hasNoJpgFromName = !file.name.endsWith('jpg') && !file.name.endsWith('jpeg') && !file.name.endsWith('JPG') && !file.name.endsWith('JPEG');
        const isLtMaxSize = file.size / 1000 <= UPLOAD_IMG_MAX_SIZE;
        if (!isLtMaxSize) {
            return;
        }
        if (!isJpgFromMime) {
            return;
        }
        if (hasNoJpg) {
            return;
        }
        if (hasNoJpgFromName) {
            return;
        }
        if (file.status === 'uploading') {
            this.setState({ imgLoading: true });
            return;
        }
        if (file.status === 'done') {
            this.context.state.data.imgUrl = file.response.url;
            this.setState({
                imgLoading: false
            });
            this.context.setState(this.context.state);
        }
    }

    changeZoneStatus = checkStatus => {
        if (!checkStatus) {
            // this.context.state.data.country = '';
            this.context.state.data.callValue = '';
        }
        this.context.state.data.isCall = checkStatus;
        this.context.setState(this.context.state);
    }

    updateState = (key, value) => this.setState({ [key]: value });

    updateStartTime = (startTime) => {
        this.context.state.data.visibleFrom = startTime;
        this.context.setState(this.context.state);
    }

    updateEndTime = (endTime) => {
        this.context.state.data.visibleTo = endTime;
        this.context.setState(this.context.state);
    }

    handleStartOpenChange = open => {
        if (!open) {
            this.setState({ endOpen: true });
        }
    };

    handleEndOpenChange = open => {
        this.setState({ endOpen: open });
    };

    // 配置表单赋默认值
    setPluginMetaDefaultValue = () => {

        const pluginMeta = PluginMetaExample;
        // if (pluginMeta.ui) {
        //   if (pluginInfo) {
        //     for (const item of pluginMeta.ui) {
        //       item.value = pluginInfo[item.name];
        //     }
        //   }
        const pluginMetaData = { data: {} };
        for (const item of pluginMeta.ui) {
            pluginMetaData.data[item.name] = item.value;
        }

        this.setState({
            pluginMeta,
            pluginMetaData,
        });
        // }
        //   }
        // }
    }
    onSearchGroup = (q) => {
        if (this.timeout) {
            clearTimeout(this.timeout);
            this.timeout = null;
        }

        this.timeout = setTimeout(() => {
            MmsService.getGoodList().then((res) => {
                const groupMap = {};
                const groups = [];
                this.state.groups.concat(res.rows).map(r => {
                    if (!groupMap[r.id]) {
                        groupMap[r.id] = r;
                        groups.push(r);
                    }
                });
                this.setState({ groups });
            });
        }, 300);
    }

    // updateVinsListType = (vinsListId, vinsOptions) => {
    //     const data = this.context.state.data;
    //     data.vinsListId = vinsListId;
    //     data.vinsListName = vinsOptions.props.children;
    //     this.context.setState(this.context.state);
    // };

    updateCampaignType = (campaignTypeId, campaignTypeOptions) => {
        console.log(campaignTypeId, campaignTypeOptions);
        const data = this.context.state.data;
        data.type = campaignTypeId;
        this.context.setState(this.context.state);
    };

    disabledStartDate = (startTime) => {
        if (startTime) {
            const nowDate = moment().format('YYYY-MM-DD');
            return startTime.unix() < moment().unix() && startTime.format('YYYY-MM-DD') !== nowDate;
        }
    }

    disabledEndDate = endTime => {
        const { visibleFrom } = this.context.state.data;
        if (endTime) {
            const dateStart = visibleFrom ? moment(visibleFrom) : moment();
            const nowDate = dateStart.format('YYYY-MM-DD HH:mm:ss');
            return endTime.unix() < dateStart.unix() && endTime.format('YYYY-MM-DD HH:mm:ss') !== nowDate;
        }
    };

    getFileMimeType(file) {
        const reader = new FileReader();
        reader.readAsArrayBuffer(file);
        return new Promise((resolve, reject) => {
            reader.onload = (event) => {
                try {
                    let buffer = [...Buffer.from(event.target.result)];
                    // 仅要文件的前四位就够了
                    buffer = buffer.splice(0, 4);
                    console.log(buffer, 'buffer');
                    buffer.forEach((num, i, arr) => {
                        arr[i] = num.toString(16).padStart(2, '0');
                    });
                    console.log(buffer.join(''), 'bufferstring');
                    resolve(buffer.join('').slice(0, 6) === 'ffd8ff');
                } catch (e) {
                    reject();
                }
            };
        });
    }

    render() {
        const {
            campaignList,
            loadingCampaign,
            imgLoading,
            previewVisible,
            previewTitle,
            previewImage,
            groups,
            endOpen
        } = this.state;
        const { TextArea } = Input;
        const formData = this.context.state.data;
        const uploadButton = (
            <div>
                {imgLoading ? <LoadingOutlined /> : <PlusOutlined />}
                <div style={{ marginTop: 8 }}>Add Image</div>
            </div>
        );
        const campaignListOptions = Array.isArray(campaignList) && campaignList.map(item => <Option key={item.uuid}>{item.title}</Option>);
        const groupOptions = Array.isArray(groups) && groups.map(item => <Option key={item.id}>{item.name}</Option>);
        const typeOptions = CAMPAIGN_TYPES.map(item => <Option key={item.value}>{item.name}</Option>)
        return (
            <>
                <Form layout="horizontal" className="ant-form-large">
                    <FormItem {...formItemLayout}
                        required
                        label="Message name"
                    >
                        <Input
                            value={formData.name}
                            placeholder="Only for internal identification, to locate message"
                            maxLength={60}
                            onChange={e => { formData.name = e.target.value.trim(); this.context.setState(this.context.state); }} />
                    </FormItem>
                    <FormItem {...formItemLayout}
                        required
                        className="mms-campaign-select"
                        label="Associated marketing campaign"
                        help="请准确选择对应的CMC活动名称，如果未选择，可能会对数据统计造成影响。"
                        className="mms-campaign-item">
                        <Select
                            placeholder="Please select campaign"
                            allowClear
                            loading={loadingCampaign}
                            value={formData.uuid}
                            showSearch
                            notFoundContent="Not Found"
                            filterOption={(input, option) =>
                                option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
                            }
                            onChange={this.onChangeCampaign}
                        >
                            {campaignListOptions}
                        </Select>
                    </FormItem>
                    {/* <FormItem {...formItemLayout} required label="VINS" className="mms-campaign-item">
                        <Select
                            value={String(formData.vinsListId) || null}
                            showSearch
                            onSearch={this.onSearchGroup}
                            placeholder=""
                            notFoundContent="Not Found"
                            optionFilterProp="children"
                            filterOption={(input, option) =>
                                option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
                            }
                            onChange={this.updateVinsListType}
                        >
                            {groupOptions}
                        </Select>
                    </FormItem> */}
                    <FormItem {...formItemLayout} required label="Type">
                        <Select
                            value={formData.type}
                            notFoundContent="Not Found"
                            optionFilterProp="children"
                            filterOption={(input, option) =>
                                option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
                            }
                            onChange={this.updateCampaignType}
                        >
                            {typeOptions}
                        </Select>
                    </FormItem>
                    <FormItem {...formItemLayout} label="Title" required>
                        <Input
                            value={formData.title}
                            placeholder="Please enter title"
                            maxLength={50}
                            onChange={e => { formData.title = e.target.value; this.context.setState(this.context.state); }} />
                    </FormItem>
                    <FormItem {...formItemLayout} label="Text" required>
                        <TextArea
                            value={formData.text}
                            placeholder="Please enter text"
                            maxLength={5000}
                            autoSize={{ minRows: 2, maxRows: 5 }}
                            onChange={e => { formData.text = e.target.value; this.context.setState(this.context.state); }} />
                    </FormItem>
                    <FormItem {...formItemLayout} label="Call Button">
                        <Switch checkedChildren="Open" unCheckedChildren="Close" onChange={this.changeZoneStatus} checked={formData.isCall} />
                    </FormItem>
                    {formData.isCall && <>
                        <FormItem {...formItemLayout} label="Call Button Phone Number" help="Not allowed to enter characters other than digits, +">
                            <Input
                                value={formData.callValue}
                                // prefix={'+86'}
                                placeholder="Please enter Phone number"
                                maxLength={50}
                                onChange={e => { formData.callValue = e.target.value.replace(/[^\d\+]/g,''); this.context.setState(this.context.state); }} />
                        </FormItem>
                    </>
                    }
                    <FormItem {...formItemLayout} label="Short Text" required>
                        <TextArea
                            value={formData.shortText}
                            placeholder="Please enter Short Text"
                            maxLength={255}
                            rows={6}
                            onChange={e => { formData.shortText = e.target.value; this.context.setState(this.context.state); }} />
                    </FormItem>
                    <FormItem {...formItemLayout} className="mms-campaign-item" label="Visible From - Visible To" required>
                        <DatePicker
                            value={formData.visibleFrom ? moment(formData.visibleFrom) : null}
                            format="YYYY-MM-DD HH:mm:ss"
                            onChange={this.updateStartTime}
                            disabledDate={this.disabledStartDate}
                            showTime
                            className="mms-start-time"
                            style={{ width: '200px', marginRight: '20px' }}
                            placeholder="Visible From"
                            onOpenChange={this.handleStartOpenChange}
                        />
                        <DatePicker
                            value={formData.visibleTo ? moment(formData.visibleTo) : null}
                            format="YYYY-MM-DD HH:mm:ss"
                            onChange={this.updateEndTime}
                            disabledDate={this.disabledEndDate}
                            style={{ width: '200px' }}
                            showTime
                            placeholder="Visible To"
                            open={endOpen}
                            onOpenChange={this.handleEndOpenChange}
                        />
                    </FormItem>
                    <FormItem {...formItemLayout} label="Message Image">
                        <>
                            <Upload
                                className="avatar-uploader"
                                listType="picture-card"
                                accept=".jpg, .jpeg"
                                showUploadList={false}
                                action="/dynamic/xcc/upload/campaign/image/upload"
                                beforeUpload={this.beforeUpload.bind(this)}
                                handlePreview={this.handlePreview}
                                onChange={this.handleChange}
                            >
                                {uploadButton}
                            </Upload>
                            <div>
                                <span>1.Must be 540px by 477px</span><br />
                                <span>2.Must be less than 400kb</span><br />
                                <span>3.Must be JPG filetype</span>
                            </div>
                            <Modal
                                visible={previewVisible}
                                title={previewTitle}
                                footer={null}
                                onCancel={this.handleCancel}
                            >
                                <img alt="example" style={{ width: '100%' }} src={previewImage} />
                            </Modal>
                        </>
                    </FormItem>
                </Form>
            </>
        );
    }
}

export default Settings;
