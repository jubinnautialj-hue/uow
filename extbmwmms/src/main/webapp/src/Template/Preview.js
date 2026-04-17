import React, { Component } from 'react';
import './Preview.less';
import Context from './Context';
import { Tooltip, Icon, Popconfirm, Button as CL_Button } from '@convertlab/c-design';
import { Button } from 'antd';
// var TrackingDialog = require('@convertlab/ui-common').dialog.TrackingDialog;
import TrackingDialog from './TrackingDialog';
var InsertVariableDialog = require('@convertlab/ui-common').dialog.InsertVariableDialog;
import { SortableContainer, SortableElement } from 'react-sortable-hoc';
import arrayMove from 'array-move';

const SortableItem = SortableElement(
    ({ element }) => <div>{element}</div>   // The wrapping div is necessary. See https://github.com/clauderic/react-sortable-hoc/issues/305
);

const SortableList = SortableContainer(({ items }) => {
    return <div name="content">
        {items.map((value, index) =>
            <SortableItem disabled={value.props.name == "subject" || value.props.name == "td" || value.type == "button"}
                key={`item-${index}`} index={index} element={value} />
        )}
    </div>;
});

const replaceAll = (str, pattern, replacement) => {
    let start = str.indexOf(pattern);
    while (start != -1) {
        str = str.slice(0, start) + str.slice(start).replace(pattern, replacement);
        start = str.indexOf(pattern, start + replacement.length);
    }
    return str;
};

const getURLFromShortLink = (href, source, contentName) => {
    try {
        const link = new URL(href);
        const search = [];

        let addSource = !!source,
            addContentName = !!contentName;
        link.search
            .slice(1)
            .split('&')
            .forEach((q) => {
                if (q) {
                    const [key, value] = q.split('=');

                    if (key === 'cl_sr') {
                        addSource = false;
                    } else if (key === 'cl_ctnm') {
                        addContentName = false;
                    }

                    if (value.startsWith('${') && value.endsWith('}')) {
                        search.push(`${key}=\$${value}`);
                    } else {
                        search.push(q);
                    }
                }
            });

        if (addSource) {
            search.push(source);
        }

        if (addContentName) {
            search.push(contentName);
        }

        link.search = search.join('&');

        href = decodeURI(link.href);
    } catch (e) {
        console.log('getURLFromShortLink failed, ', e);
        // href is not valid, ignore
    }

    return href;
};

const RegExps = {
    shortLink: new RegExp(`((?:https?|ftp|file):\/\/[-A-Z0-9+&@#\/%?=~_|!:,.;\\$\\{\\}]*[-A-Z0-9+&@#\/%=~_\\$\\{\\}])`, 'i'),
    notShortLink: new RegExp(`\\$\\{([^@}]+?)!(&quot;|"|')([^}]*?)(&quot;|"|')\\}`, 'g'),
};

const getSMSContentHTML = (text, meta) => {
    const { href = '' } = meta || {};
    const hasUrl = href ? (text.indexOf(href) > -1) : false;

    if (hasUrl) {
        text = text.replace(href, `<span url="${href}" class="editAttr" modal="isLink" contenteditable="false">${decodeURI(href)}</span>`);
    }

    const variables = text.match(RegExps.notShortLink);
    let variablesCount = 0;

    if (variables) {
        variablesCount = variables.length;
        variables.forEach((prop) => {
            text = replaceAll(text, prop, `<span class="editAttr" modal="isProp" contenteditable="false">${prop}</span>`);
        });
    }
    return { hasUrl, html: text, variablesCount };
};


class Preview extends Component {
    static contextType = Context;

    constructor(props) {
        super(props);
        this.state = {
            editing: undefined,
            deleting: undefined,
            dragging: false,
            hasUrl: false,
            varsModal: true
        };

    }

    onChangeValue = e => {
        let content = this.context.state.data.content[this.state.editing]
        content.value = e
        this.context.setState(this.context.state)
    }

    onEditClick = (e) => {
        let inputDOM = e.target;
        this.setState({ inputDOM, modal: inputDOM.getAttribute("modal") });
    }

    render() {
        const { channel } = this.props;

        const { meta = {}, content = [] } = this.context.state.data;

        let hasLink = false;
        content.map(item => {
            const { hasUrl, html, variablesCount } = getSMSContentHTML(item.value, meta);
            item.html = html;
            hasLink = hasLink || hasUrl;
        })
        return <div className="sms-phone">
            <div className="screen" dragging={this.state.dragging ? "" : undefined}
                editing={this.state.editing != undefined ? "" : undefined}
                deleting={this.state.deleting != undefined ? "" : undefined}>
                <div name="status-bar"></div>
                <SortableList ref="sortableList" distance={1} onSortStart={() => {
                    this.setState({ dragging: true });
                }} onSortEnd={({ oldIndex, newIndex }) => {
                    this.setState({ dragging: false });
                    if (!newIndex) newIndex = 1;
                    this.context.state.data.content = arrayMove(this.context.state.data.content, oldIndex - 1, newIndex - 1);
                    this.context.setState(this.context.state);
                }} items={[
                    <div name="subject" className="sms-component">
                        来自{this.context.state.data.signature}：{this.context.state.data.subject}
                    </div>,
                    ...content.map(
                        (content, i) =>
                            content.type == 'text' ?
                                <div className="sms-component" editing={i == this.state.editing ? "" : undefined}
                                    deleting={i == this.state.deleting ? "" : undefined}>
                                    <div name="content" ref={`content${i}`}
                                        contentEditable={i == this.state.editing}
                                        onKeyDown={e => {
                                            if (e.keyCode === 13) {
                                                document.execCommand('insertHTML', false, '\n');
                                                e.preventDefault();
                                            }
                                        }}
                                        onClick={e => {
                                            this.insertPos = window.getSelection().getRangeAt(0);
                                        }}
                                        onBlur={e => {
                                            this.insertPos = window.getSelection().getRangeAt(0);
                                        }}
                                        dangerouslySetInnerHTML={{
                                            __html: content.html
                                        }}
                                    ></div>
                                    {(this.state.editing == null) && <Button.Group>
                                        <CL_Button ghost
                                            onClick={async () => {
                                                this.setState({ editing: i, contentElement: this.refs[`content${i}`] });
                                                this.contentBackup = content.value;
                                                var dom = this.refs[`content${i}`];
                                                $(dom).find('.editAttr').on("click", this.onEditClick);
                                                setTimeout(() => {
                                                    dom.focus();
                                                }, 0);
                                            }}
                                        >编辑</CL_Button>
                                        <Popconfirm title="确认删除该文本吗？"
                                            onVisibleChange={visible => {
                                                this.setState({ deleting: visible ? i : undefined });
                                            }}
                                            onConfirm={() => {
                                                this.context.state.data.content.splice(i, 1);
                                                this.context.setState(this.context.state);
                                                if (i == this.state.editIndex) {
                                                    this.setState({ editIndex: null, hasUrl: false })
                                                }
                                            }}>
                                            <Button ghost>删除</Button>
                                        </Popconfirm>
                                    </Button.Group>}
                                    {(i == this.state.editing) && <div name="toolbar">
                                        {
                                            this.state.editIndex == null && !hasLink &&
                                            <CL_Button type="link" size="small" icon="link" onClick={() => {
                                                var e = this.refs[`content${i}`];
                                                this.setState({ editing: i, contentElement: e, inputDOM: document.createElement('a'), modal: 'isLink' });
                                            }}>插入链接</CL_Button>
                                        }
                                        {
                                            this.state.editIndex == null &&
                                            <CL_Button type="link" size="small" icon="link" onClick={() => {
                                                var e = this.refs[`content${i}`];
                                                this.setState({ editing: i, contentElement: e, inputDOM: { innerText: '' }, modal: 'isProp' });
                                            }}>插入变量</CL_Button>
                                        }
                                        <Tooltip title="取消">
                                            <CL_Button type="link" name="cancel" size="small" icon="close" onClick={() => {
                                                var dom = this.refs[`content${i}`];
                                                $(dom).find('.editAttr').off("click");
                                                // set it to e.innerText and then revert it back to contentBackup, to force rerender
                                                content.value = dom.innerText;
                                                this.setState({ editing: null, contentElement: null }, () => {
                                                    content.value = this.contentBackup;
                                                    this.setState({ editing: null });
                                                });
                                                if (i == this.state.editIndex && !this.state.hasUrl) {
                                                    this.setState({ editIndex: null })
                                                }
                                            }}></CL_Button>
                                        </Tooltip>
                                        <Tooltip title="确定">
                                            <CL_Button type="link" name="ok" size="small" icon="check" onClick={() => {
                                                var dom = this.refs[`content${i}`];
                                                $(dom).find('.editAttr').off("click");
                                                content.value = dom.innerText;
                                                this.setState({ editing: null, contentElement: null });
                                            }}></CL_Button>
                                        </Tooltip>
                                    </div>}
                                </div> :
                                content.type == 'picture' ?
                                    <div className="picture-component"
                                        deleting={i == this.state.deleting ? "" : undefined}>
                                        <img src={content.value}></img>
                                        {(this.state.editing == null) && <Button.Group>
                                            <Button ghost
                                                onClick={async () => {
                                                    content.value = await selectPicture();
                                                    this.context.setState(this.context.state);
                                                }}
                                            >编辑</Button>
                                            <Popconfirm title="确认删除该图片吗？"
                                                onVisibleChange={visible => {
                                                    this.setState({ deleting: visible ? i : undefined });
                                                }}
                                                onConfirm={() => {
                                                    this.context.state.data.content.splice(i, 1);
                                                    this.context.setState(this.context.state);
                                                }}
                                            >
                                                <Button ghost>删除</Button>
                                            </Popconfirm>
                                        </Button.Group>}
                                    </div> :
                                    undefined
                    ),
                    <button>
                        <Icon type="plus"></Icon>添加版块
                        <Button.Group>
                            <Button ghost onClick={e => {
                                this.context.state.data.content.push({ type: 'text', value: "" });
                                this.context.setState(this.context.state);
                                this.setState({ editing: this.context.state.data.content.length - 1 }, () => {
                                    this.contentBackup = this.context.state.data.content[this.context.state.data.content.length - 1].value;
                                    this.refs[`content${this.context.state.data.content.length - 1}`].focus();
                                }, 0);
                            }}>添加文本</Button>
                            <Button ghost onClick={async e => {
                                this.context.state.data.content.push({ type: 'picture', value: await selectPicture() });
                                this.context.setState(this.context.state);
                            }}>添加图片</Button>
                        </Button.Group>
                    </button>,
                    <div name="td" className="sms-component">
                        TD退订
                    </div>
                ]} helperContainer={
                    ReactDOM.findDOMNode(this.refs.sortableList)
                } />
                {
                    this.state.modal == 'isLink' &&
                    <TrackingDialog
                        linkSettings={
                            {
                                track: false,
                                openInNew: false,
                            }
                        }
                        trackMeta={false}
                        meta={this.context.state.data.meta || {}}
                        unWrap={() => {
                            // wrapper.setText('');
                            // this.destroy();

                            // const style = new CKEDITOR.style({
                            //     element: 'a',
                            //     type: CKEDITOR.STYLE_INLINE,
                            //     alwaysRemoveElement: 1,
                            // });
                            // editor.removeStyle(style);
                            // editor.fire('change');
                            // smsTemplate.eventMeta = null;
                        }}
                        wrap={(attr, { href, displayText, attrs }) => {
                            let inputDOM = this.state.inputDOM;
                            [
                                'tags',
                                'href',
                                'id',
                                'data-cl-id',
                                'data-cl-name',
                                'data-cl-event',
                                //'class',
                                'target',
                            ].map((key) => {
                                inputDOM.removeAttribute(key);
                            });
                            Object.keys(attrs).map(key => {
                                inputDOM.setAttribute(key, attrs[key]);
                            });

                            if (inputDOM.classList && inputDOM.classList.contains('editAttr')) {
                                let { href: oldHref } = this.context.state.data.meta || {}
                                inputDOM.innerText = inputDOM.innerText.replace(oldHref, href);
                                inputDOM.onclick = this.onEditClick;
                            } else {
                                var span = document.createElement('span');
                                span.innerText = href;
                                span.className = "editAttr";
                                span.contentEditable = false;

                                span.setAttribute('modal', 'isLink');
                                span.onclick = this.onEditClick;
                                this.insertPos.insertNode(span);
                            }


                            let content = this.context.state.data.content[this.state.editing]
                            content.value = this.state.contentElement.innerText;
                            this.context.state.data.meta = {
                                ...this.context.state.data.meta || {},
                                ...attrs,
                                url: href,
                                eventForFrontend: attrs['data-cl-event-for-frontend'],
                            };
                            this.setState({ modal: false }, () => {
                                $(this.state.contentElement).find('.editAttr').on("click", this.onEditClick);
                            });
                        }
                        }
                        wrapper={this.state.inputDOM}
                        onClose={() => this.setState({ modal: false })}
                    />
                }
                {this.state.modal == 'isProp' &&
                    <InsertVariableDialog
                        insert={(text) => {
                            let inputDOM = this.state.inputDOM;
                            if (inputDOM.classList && inputDOM.classList.contains('editAttr')) {
                                inputDOM.innerText = text;
                            } else {
                                var span = document.createElement('span');
                                span.innerText = text;
                                span.className = "editAttr";
                                span.contentEditable = false;
                                span.setAttribute('modal', 'isProp');
                                span.onclick = this.onEditClick;
                                this.insertPos.insertNode(span);
                            }
                        }
                        }
                        wrapper={this.state.inputDOM}
                        enabledTypes={["customer"]}
                        onClose={() => this.setState({ modal: false })}
                    />
                }
            </div>
        </div>;
    }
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
