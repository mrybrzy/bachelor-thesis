import React, {useState} from 'react';
import {Button, Form, Modal} from 'react-bootstrap';
import EmojiPicker from 'emoji-picker-react';

const EmojiPickerModal = ({onEmojiSelect}) => {
    const [show, setShow] = useState(false);
    const [selectedEmoji, setSelectedEmoji] = useState({
        emoji: '😄',
        unified: '1f604'
    });
    const handleShow = () => {
        setShow(true);
        console.log("Modal opened");
    };

    const handleClose = () => {
        onEmojiSelect(selectedEmoji);
        console.log("Changed to: ", selectedEmoji);
        setShow(false);
    };

    const handleEmojiClick = (emojiData, event) => {
        setSelectedEmoji(emojiData);
    };

    return (
        <div style={{display: 'flex', alignItems: 'center', gap: '10px'}}>
            <Button variant="primary" onClick={handleShow}>
                Select Emoji
            </Button>

            <div
                style={{
                    fontSize: '40px',
                    width: '40px',
                    height: '40px',
                    display: 'flex',
                    justifyContent: 'center',
                    alignItems: 'center',
                    overflow: 'hidden',
                }}
            >
                <p style={{margin: 0, lineHeight: '1'}}>{selectedEmoji.emoji}</p>
            </div>


            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Pick an Emoji</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <EmojiPicker style={{width: '100%'}} onEmojiClick={handleEmojiClick} disableSearchBar={true}/>
                </Modal.Body>
                <Modal.Footer>
                    <Form.Control
                        type="text"
                        value={selectedEmoji.emoji || ''}
                        placeholder="Selected Emoji"
                        readOnly
                        style={{
                            fontSize: '24px',
                            textAlign: 'center',
                            height: '40px',
                            width: '100%',
                            cursor: 'default',
                        }}
                    />

                    <Button variant="primary" onClick={handleClose}>
                        Save Emoji
                    </Button>
                </Modal.Footer>
            </Modal>
        </div>
    );
};
export default EmojiPickerModal;
