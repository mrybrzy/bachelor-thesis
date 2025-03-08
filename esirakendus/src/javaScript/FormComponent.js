import React, {useEffect, useState} from "react";
import {Button, Col, Form, Row} from "react-bootstrap";
import axios from "axios";
import ColorPickerModal from './ColorPickerModal';
import EmojiPickerModal from './EmojiPickerModal';
import "bootstrap/dist/css/bootstrap.min.css";
import './FormComponent.css';

const FormComponent = () => {
    const [name, setName] = useState("");
    const [color, setColor] = useState("#000000");
    const [emoji, setEmoji] = useState({
        emoji: '😄',
        unified: '1f604'
    });

    const handleNameChange = (event) => {
        setName(event.target.value);
    }

    const handleColorChange = (selectedColor) => {
        setColor(selectedColor);
    };

    const handleEmojiChange = (selectedEmoji) => {
        console.log("Selected Emoji:", selectedEmoji);
        if (selectedEmoji && selectedEmoji.unified) {
            setEmoji(selectedEmoji);
        } else {
            setEmoji(null);
        }
    };

    useEffect(() => {
        console.log("selected color in form", color);
    }, [color]);
    useEffect(() => {
        if (emoji) {
            console.log("emoji was changed to", emoji.unified);
        }
    }, [emoji]);

    const handleSubmit = async (event) => {
        event.preventDefault();

        const token = localStorage.getItem('token');
        console.log('Token:', token);

        const emojiUnicode = emoji?.unified || '';
        console.log('Emoji being sent:', emojiUnicode);

        if (!name || name.trim() === "") {
            alert("Name is required. Please enter a category name.");
            return;
        }

        const payload = {
            "name": name,
            "color": color,
            "emojiUnicodeRepresentation": emojiUnicode,
            "author": localStorage.getItem("username"),
        };
        console.log('Payload being sent:', payload);

        try {
            await axios.post('/api/category', payload, {
                headers: {
                    'Authorization': `Bearer ${token}`,
                }
            });
            console.log("Category created successfully");
            window.location.reload();
        } catch (error) {
            console.error("Error creating category", error);
            alert("Error creating category.");
        }
    };


    return (
        <div className="container form-container">
            <h1 className="my-4">Form with Color and Emoji Picker</h1>
            <Form onSubmit={handleSubmit} className="form-box">
                <Row>
                    <Col md={6}>
                        <Form.Group controlId="name">
                            <Form.Label>Name</Form.Label>
                            <Form.Control
                                type="text"
                                name="name"
                                value={name}
                                onChange={handleNameChange}
                                placeholder="Enter category name"
                            />
                        </Form.Group>
                    </Col>

                    <Col md={6}>
                        <Form.Group controlId="color">
                            <Form.Label>Color</Form.Label>
                            <div className="color-picker-container">
                                <ColorPickerModal
                                    selectedColor={color}
                                    onColorSelect={handleColorChange}
                                />
                            </div>
                        </Form.Group>
                    </Col>

                    <Col md={6}>
                        <Form.Group controlId="emoji">
                            <Form.Label>Emoji</Form.Label>
                            <div className="emoji-picker-container">
                                <EmojiPickerModal
                                    selectedEmoji={emoji}
                                    onEmojiSelect={handleEmojiChange}
                                />
                            </div>
                        </Form.Group>
                    </Col>

                    <Col md={12} className="text-center">
                        <Button variant="primary" type="submit">
                            Submit
                        </Button>
                    </Col>
                </Row>
            </Form>
        </div>
    );
};

export default FormComponent;
