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
        <>
            <Button variant="primary" onClick={handleShow}>
                Select emoji
            </Button>

            <div style={{marginTop: '20px', fontSize: '30px'}}>
                <p>{selectedEmoji.emoji}</p>
            </div>

            <Modal show={show} onHide={handleClose}>
                <Modal.Header closeButton>
                    <Modal.Title>Pick an Emoji</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <EmojiPicker
                        onEmojiClick={handleEmojiClick}
                        disableSearchBar={true}
                    />
                </Modal.Body>
                <Modal.Footer>
                    <Form.Control
                        type="text"
                        value={selectedEmoji.emoji || ''}
                        placeholder="Selected Emoji"
                        readOnly
                    />
                    <Button variant="secondary" onClick={handleClose}>
                        Close
                    </Button>
                </Modal.Footer>
            </Modal>
        </>
    );
};

export default EmojiPickerModal;
