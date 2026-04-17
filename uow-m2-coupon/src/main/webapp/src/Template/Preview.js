import React, { Component } from 'react';
import './Preview.less';
import Context from './Context';
import { Button, Tooltip, Icon, Modal, Row, Input, Popconfirm } from 'antd';
import { LabelRow } from '@convertlab/uilib';
import TrackingDialog from './TrackingDialog'

import { SortableContainer, SortableElement } from 'react-sortable-hoc';
import arrayMove from 'array-move';

const SortableItem = SortableElement(
    ({ element }) => <div>{element}</div>   // The wrapping div is necessary. See https://github.com/clauderic/react-sortable-hoc/issues/305
);

const SortableList = SortableContainer(({ items }) => {
    return <div name="content">
        {items.map((value, index) =>
            <SortableItem disabled={value.props.name == "subject" || value.props.name == "td" || value.type == "button"} key={`item-${index}`} index={index} element={value} />
        )}
    </div>;
});

class Preview extends Component {
    static contextType = Context;

    constructor(props) {
        super(props);
        this.state = {
            editing: undefined,
            deleting: undefined,
            dragging: false,
            hasUrl:false
        };
    }

    getUrl = (attr, { href, displayText, attrs }) => {
      let content = this.context.state.data.content[this.state.editing]
      content.value = this.state.preEditContent +" "+ href + " "
      this.context.state.data.meta = { ...this.context.state.data.meta||{},url: href };
      this.context.setState(this.context.state)
      this.setState({ modal: false,editIndex:this.state.editing })
      insertText(this.state.contentElement, this.cursor, ` ${href} `)
    }

    render() {
        const { channel } = this.props
        return <div className="sms-phone">
            <div className="screen" dragging={this.state.dragging ? "" : undefined} editing={this.state.editing != undefined ? "" : undefined} deleting={this.state.deleting != undefined ? "" : undefined}>
                <div name="status-bar"></div>
                <SortableList ref="sortableList" distance={1} onSortStart={() => { this.setState({ dragging: true }); }} onSortEnd={({ oldIndex, newIndex }) => {
                    this.setState({ dragging: false });
                    if (!newIndex) newIndex = 1;
                    this.context.state.data.content = arrayMove(this.context.state.data.content, oldIndex - 1, newIndex - 1);
                    this.context.setState(this.context.state);
                }} items={[
                    <div name="subject" className="sms-component">
                        来自【{channel.type == "share" ? this.context.state.data.signature : channel.sign}】：{this.context.state.data.subject}
                    </div>,
                    ...this.context.state.data.content.map(
                        (content, i) =>
                            content.type == 'text' ?
                                <div className="sms-component" editing={i == this.state.editing ? "" : undefined} deleting={i == this.state.deleting ? "" : undefined}>
                                    <div name="content" ref={`content${i}`}
                                        contentEditable={i == this.state.editing}
                                        onKeyDown={e => {
                                            // https://stackoverflow.com/a/56895931/4127811
                                            if (e.keyCode === 13) {
                                                document.execCommand('insertHTML', false, '\n');
                                                e.preventDefault();
                                            }
                                        }}
                                        onBlur={e => {
                                            this.cursor = saveCursor();
                                        }}
                                        dangerouslySetInnerHTML={{
                                            __html: 
                                                i != this.state.editing ?
                                                    linkify(content.value) :
                                                    encodeHtml(content.value)
                                        }}
                                    ></div>
                                    {(this.state.editing == null) && <Button.Group>
                                        <Button ghost
                                            onClick={async () => {
                                                this.setState({ editing: i });
                                                this.contentBackup = content.value;
                                                var e = this.refs[`content${i}`];
                                                setTimeout(() => { e.focus(); }, 0);
                                            }}
                                        >编辑</Button>
                                        <Popconfirm title="确认删除该文本吗？"
                                            onVisibleChange={visible => { this.setState({ deleting: visible ? i : undefined }); }}
                                            onConfirm={() => {
                                                this.context.state.data.content.splice(i, 1);
                                                this.context.setState(this.context.state);
                                                if(i == this.state.editIndex){
                                                    this.setState({ editIndex:null,hasUrl:false })
                                                }
                                            }}>
                                            <Button ghost>删除</Button>
                                        </Popconfirm>
                                    </Button.Group>}
                                    {(i == this.state.editing) && <div name="toolbar">
                                        {
                                            this.state.editIndex==null &&  <Button type="link" size="small" icon="link" onClick={() => {
                                              var e = this.refs[`content${i}`];
                                              this.setState({ editing: i,preEditContent: e.innerText });
                                              this.setState({ link: null, contentElement: e, modal: true });
                                            }}>插入链接</Button>
                                        }
                                        {
                                          i == this.state.editIndex &&
                                          <Button type="link" size="small" icon="link" onClick={() => {
                                            var e = this.refs[`content${i}`];
                                            this.setState({ editing: i });
                                            this.setState({ link: null, contentElement: e, modal: true });
                                          }}>编辑链接</Button>
                                        }
                                        <Tooltip title="取消">
                                            <Button name="cancel" size="small" icon="close" onClick={() => {
                                                var e = this.refs[`content${i}`];
                                                // set it to e.innerText and then revert it back to contentBackup, to force rerender
                                                content.value = e.innerText;
                                                this.setState({ editing: null }, () => {
                                                    content.value = this.contentBackup;
                                                    this.setState({ editing: null });
                                                });
                                              if(i == this.state.editIndex && !this.state.hasUrl){
                                                this.setState({ editIndex:null })
                                              }
                                            }}></Button>
                                        </Tooltip>
                                        <span name="hr"></span>
                                        <Tooltip title="确定">
                                            <Button name="ok" size="small" icon="check" onClick={() => {
                                                var e = this.refs[`content${i}`];
                                                content.value = e.innerText;
                                                this.setState({ editing: null });
                                                if(i == this.state.editIndex){
                                                    this.setState({ hasUrl:true })
                                                }
                                            }}></Button>
                                        </Tooltip>
                                    </div>}
                                </div> :
                            content.type == 'picture' ?
                                <div className="picture-component" deleting={i == this.state.deleting ? "" : undefined}>
                                    <img src={content.value}></img>
                                    {(this.state.editing == null) && <Button.Group>
                                        <Button ghost
                                            onClick={async () => {
                                                content.value = await selectPicture();
                                                this.context.setState(this.context.state);
                                            }}
                                        >编辑</Button>
                                        <Popconfirm title="确认删除该图片吗？"
                                            onVisibleChange={visible => { this.setState({ deleting: visible ? i : undefined }); }}
                                            onConfirm={() => {
                                                this.context.state.data.content.splice(i, 1);
                                                this.context.setState(this.context.state);
                                            }}
                                        >
                                            <Button ghost>删除</Button>
                                        </Popconfirm>
                                    </Button.Group>}
                                </div> :
                              content.type == 'surl' ?
                                <div className="sms-component" editing={i == this.state.editing ? "" : undefined} deleting={i == this.state.deleting ? "" : undefined}>
                                  <div name="content" ref={`content${i}`}
                                       contentEditable={i == this.state.editing}
                                       onKeyDown={e => {
                                         // https://stackoverflow.com/a/56895931/4127811
                                         if (e.keyCode === 13) {
                                           document.execCommand('insertHTML', false, '\n');
                                           e.preventDefault();
                                         }
                                       }}
                                       onBlur={e => {
                                         this.cursor = saveCursor();
                                       }}
                                       dangerouslySetInnerHTML={{
                                         __html:
                                           i != this.state.editing ?
                                             linkify(content.value) :
                                             encodeHtml(content.value)
                                       }}
                                  ></div>
                                  {(this.state.editing == null) && <Button.Group>
                                    <Button ghost
                                            onClick={() => {
                                              let ele = this.refs[`content${i}`];
                                              this.setState({ contentElement: ele, modal: true });
                                            }}
                                            // onClick={async () => {
                                            //   this.setState({ editing: i });
                                            //   this.contentBackup = content.value;
                                            //   var e = this.refs[`content${i}`];
                                            //   setTimeout(() => { e.focus(); }, 0);
                                            // }}
                                    >编辑</Button>
                                    <Popconfirm title="确认删除该文本吗？"
                                                onVisibleChange={visible => { this.setState({ deleting: visible ? i : undefined }); }}
                                                onConfirm={() => {
                                                  this.context.state.data.content.splice(i, 1);
                                                  this.context.setState(this.context.state);
                                                }}>
                                      <Button ghost>删除</Button>
                                    </Popconfirm>
                                  </Button.Group>}

                                </div>
                                :
                                undefined
                    ),
                    <button>
                        <Icon type="plus"></Icon>添加版块
                        <Button.Group>
                            <Button ghost onClick={e => { this.context.state.data.content.push({ type: 'text', value: "" }); this.context.setState(this.context.state); this.setState({ editing: this.context.state.data.content.length - 1 }, () => { this.contentBackup = this.context.state.data.content[this.context.state.data.content.length - 1].value; this.refs[`content${this.context.state.data.content.length - 1}`].focus(); }, 0); }}>添加文本</Button>
                            <Button ghost onClick={async e => { this.context.state.data.content.push({ type: 'picture', value: await selectPicture() }); this.context.setState(this.context.state); }}>添加图片</Button>
                            {/*<Button ghost onClick={e => {*/}
                                {/*this.context.state.data.content.push({ type: 'surl', value: "" });this.context.setState(this.context.state,()=> {*/}
                                {/*let ele = this.refs[`content${this.context.state.data.content.length-1}`]*/}
                                {/*this.setState({ contentElement: ele, modal: true });*/}
                              {/*});*/}
                            {/*}}>插入链接</Button>*/}
                        </Button.Group>
                    </button>,
                    <div name="td" className="sms-component">
                        TD退订
                    </div>
                ]} helperContainer={
                    ReactDOM.findDOMNode(this.refs.sortableList)
                } />
                {/*{this.state.modal && <Modal visible*/}
                    {/*onOk={() => {*/}
                        {/*this.setState({ modal: false });*/}
                        {/*insertText(this.state.contentElement, this.cursor, ` ${this.state.link} `);*/}
                    {/*}} onCancel={() => {*/}
                        {/*this.setState({ modal: false });*/}
                    {/*}}*/}
                    {/*title="插入链接"*/}
                    {/*okText='确定'*/}
                    {/*cancelText='取消'*/}
                    {/*className="inmodal"*/}
                {/*>*/}
                    {/*<LabelRow title="链接地址">*/}
                        {/*<Input onChange={e => { this.setState({ link: e.target.value }); }} value={this.state.link}></Input>*/}
                    {/*</LabelRow>*/}
                {/*</Modal>}*/}
              {
                  this.state.modal && <TrackingDialog
                    wrap={(attr, { href, displayText, attrs }) => this.getUrl(attr, { href, displayText, attrs })}
                    onClose={() => this.setState({ modal:false })}
                  />
              }
            </div>
        </div>;
    }
}

// from https://stackoverflow.com/questions/1500260/detect-urls-in-text-with-javascript
var urlRegex =/(\b(?:https?|ftp|file):\/\/[-A-Z0-9+&@#\/%?=~_|!:,.;]*[-A-Z0-9+&@#\/%=~_|])/i;
function linkify(text) {
    var component = text.split(urlRegex);
    return component.map((component, i) =>
        i % 2 ?
            `<a href="${component}" target="_blank">${component}</a>` :
            encodeHtml(component)
    ).join('');
}

function encodeHtml(str) {
    return str.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;').replace(/"/g, '&quot;');
}

function saveCursor() {
    return window.getSelection().focusOffset;
}

function insertText(e, position, text) {
    // div[contenteditable] has no child nodes initially, so create an empty node to define the range
    if (!e.childNodes[0])
        e.appendChild(document.createTextNode(''));
    var range = document.createRange();
    range.setStart(e.childNodes[0], position);
    range.insertNode(document.createTextNode(text));
    e.innerHTML = e.innerHTML;  // merge split text nodes into one
    setTimeout(() => {
        e.focus();
        var range = document.createRange();
        range.setStart(e.childNodes[0], position + text.length);
        window.getSelection().removeAllRanges();
        window.getSelection().addRange(range);
    }, 0);
}

async function selectPicture() {
    return new Promise(resolve => {
        var file = $('<input type=file accept=".jpg,.png,.jpeg">');
        $(file).change(async () => {
            var reader = new FileReader();
            reader.onloadend = () => {
                resolve(reader.result);
            };
            reader.readAsDataURL(file[0].files[0]);
        });
        $(file).trigger('click');
    });
}

export default Preview;
