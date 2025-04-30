import React, {useEffect, useState} from 'react';
import {Alert, Button, Modal, Spinner} from 'react-bootstrap';
import CategoryCreationModal from "./CategoryCreationModal";
import {getRequest} from "../authentication/Auth";
import PropTypes from "prop-types";
import {useTranslation} from 'react-i18next';

const CategoryItemModal = ({onCategorySelect, budgetType}) => {
    const {t, ready} = useTranslation();
    const [items, setItems] = useState([]);
    const [loading, setLoading] = useState(true);
    const [show, setShow] = useState(false);
    const [errorMessage, setErrorMessage] = useState("");

    useEffect(() => {
        const fetchItems = async () => {
            setLoading(true);
            try {
                const response = await getRequest(`/api/category/${budgetType}`);
                if (response.status === 200) {
                    setItems(response.data.map((item, index) => ({
                        ...item,
                        uniqueKey: item.id || `fallback-${index}`
                    })));
                } else if (response?.error) {
                    setErrorMessage(response.error);
                }
            } finally {
                setLoading(false);
            }
        };

        fetchItems();

        return () => {
            setItems([]);
        };
    }, [show, budgetType]);
    if (!ready) return null;

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    const handleCategoryClick = (category) => {
        onCategorySelect(category);
        handleClose();
    };

    const handleShow = () => setShow(true);
    const handleClose = () => setShow(false);

    return (
        <>

            <Button
                variant="primary"
                onClick={handleShow}
                className="w-100"
            >
                {t('category.chooseCategory')}
            </Button>
            <Modal show={show} onHide={handleClose} centered>
                <Modal.Header closeButton>
                    <Modal.Title>{t('category.chooseCategory')}</Modal.Title>
                </Modal.Header>
                <Modal.Body>
                    <div style={{marginBottom: 25}}>
                        <CategoryCreationModal onCategoryCreate={handleCategoryClick} budgetType={budgetType}/>
                    </div>

                    {loading && (
                        <div className="text-center">
                            <Spinner animation="border"/>
                        </div>
                    )}

                    {!loading && items.length > 0 && (
                        items.map((item) => (
                            <div
                                key={item.uniqueKey}
                                style={{
                                    backgroundColor: item.color || "transparent",
                                    padding: "10px",
                                    margin: "5px 0",
                                    borderRadius: "5px",
                                    display: 'flex',
                                    justifyContent: 'center',
                                    alignItems: 'center',
                                }}
                                onClick={() => handleCategoryClick(item)}
                            >
                                <strong
                                    style={{marginRight: '10px'}}>  {t(`category.${item.categoryId}`, {defaultValue: item.name})}
                                </strong>
                                <span>{convertToEmoji(item.emojiUnicodeRepresentation) || ""}</span>
                            </div>
                        ))
                    )}

                    {errorMessage && (
                        <div className="w-100 px-3 pt-3">
                            <Alert variant="danger" className="w-100 mb-0">
                                {errorMessage}
                            </Alert>
                        </div>
                    )}
                </Modal.Body>
            </Modal>
        </>
    );
};

CategoryItemModal.propTypes = {
    onCategorySelect: PropTypes.func.isRequired,
};

export default CategoryItemModal;