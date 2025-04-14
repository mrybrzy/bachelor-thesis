import React, {useState} from "react";
import {Button, Col, Form, Modal, Row} from "react-bootstrap";
import ColorPickerModal from "./ColorPickerModal";
import EmojiPickerModal from "./EmojiPickerModal";
import PropTypes from 'prop-types';
import "bootstrap/dist/css/bootstrap.min.css";
import {getUser, postRequest} from "../Auth";

const CategoryCreationModal = ({onCategoryCreate, budgetType}) => {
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
        const emojiUnicode = emoji?.unified || "";

        if (!name || name.trim() === "") {
            alert("Name is required. Please enter a category name.");
            return;
        }

        const payload = {
            name: name,
            categoryType: budgetType,
            color: color,
            emojiUnicodeRepresentation: emojiUnicode,
            authorEmail: await getUser(),
        };
        try {
            const response = await postRequest("/api/category", payload)
            if (response.status === 201) {
                onCategoryCreate(response.data);
                setName("");
                handleClose();
            }
        } catch (error) {
            console.error("Error creating category", error);
        }
        console.log("Category created successfully");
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
