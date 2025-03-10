import React, {useState} from "react";
import {Button, Col, Form, Modal, Row} from "react-bootstrap";
import axios from "axios";
import ColorPickerModal from "./ColorPickerModal";
import EmojiPickerModal from "./EmojiPickerModal";
import PropTypes from 'prop-types';
import "bootstrap/dist/css/bootstrap.min.css";

const CategoryCreationModal = ({onCategoryCreate}) => {
    const [show, setShow] = useState(false);
    const [name, setName] = useState("");
    const [color, setColor] = useState("#ffffff");
    const [emoji, setEmoji] = useState({
        emoji: "❓",
        unified: "2753",
    });

    const handleShow = () => setShow(true);
    const handleClose = () => setShow(false);

    const handleNameChange = (event) => {
        setName(event.target.value);
    };

    const handleColorChange = (selectedColor) => {
        setColor(selectedColor);
    };

    const handleEmojiChange = (selectedEmoji) => {
        setEmoji(selectedEmoji);
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        const token = localStorage.getItem("token");
        const emojiUnicode = emoji?.unified || "";

        if (!name || name.trim() === "") {
            alert("Name is required. Please enter a category name.");
            return;
        }

        const payload = {
            name: name,
            color: color,
            emojiUnicodeRepresentation: emojiUnicode,
            author: localStorage.getItem("username"),
        };
        try {
            const response = await axios.post("/api/category", payload, {
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });
            console.log("Category created successfully");
            onCategoryCreate(response.data);
            setName("");
            handleClose();
        } catch (error) {
            console.error("Error creating category", error);
            alert("Error creating category.");
        }
    };

    return (
        <>
            <Button variant="primary" onClick={handleShow}>Create Your own Category</Button>
            <Modal show={show} onHide={handleClose} centered size="sm">
                <Modal.Header closeButton>
                    <Modal.Title>Create your own category</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <Form onSubmit={handleSubmit}>
                        <Form.Group controlId="name">
                            <Form.Control
                                type="text"
                                name="name"
                                value={name}
                                onChange={handleNameChange}
                                placeholder="Enter category name"
                            />
                        </Form.Group>

                        <Row style={{marginTop: "15px"}} className="d-flex align-items-center">
                            <Col xs={6}>
                                <ColorPickerModal selectedColor={color} onColorSelect={handleColorChange}/>
                            </Col>
                            <Col xs={6}>
                                <EmojiPickerModal selectedEmoji={emoji} onEmojiSelect={handleEmojiChange}/>
                            </Col>
                        </Row>

                        <Button variant="primary" type="submit" onClick={handleSubmit}
                                style={{width: "100%", marginTop: "15px"}}>
                            Submit
                        </Button>
                    </Form>
                </Modal.Body>
            </Modal>
        </>
    );
};

CategoryCreationModal.propTypes = {
    onCategoryCreate: PropTypes.func.isRequired,
};

export default CategoryCreationModal;
