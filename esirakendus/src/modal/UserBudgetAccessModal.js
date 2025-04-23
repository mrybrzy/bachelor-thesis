import React, {useEffect, useState} from 'react';
import {Alert, Button, Form, ListGroup, Modal} from 'react-bootstrap';
import {deleteRequest, displayErrorMessage, getRequest, postRequest} from '../authentication/Auth';
import {useTranslation} from "react-i18next";

const UserBudgetAccessModal = ({show, selectedBudget, handleClose, onModalClose}) => {
    const [mode, setMode] = useState('viewer');
    const [email, setEmail] = useState('');
    const [successMessage, setSuccessMessage] = useState(null);
    const [userBudgetAccessList, setUserBudgetAccessList] = useState([]);
    const [errorMessage, setErrorMessage] = useState("");
    const {t, ready} = useTranslation();

    useEffect(() => {
        const clear = displayErrorMessage(errorMessage, setErrorMessage, true);
        return clear;
    }, [errorMessage]);
    useEffect(() => {
        if (show && selectedBudget) {
            const fetchUsers = async () => {

                const response = await getRequest(`/api/user-budget-access/users/${selectedBudget.budgetId}`);
                if (response.status === 200) {
                    setUserBudgetAccessList(response.data);
                }
                if (response?.error) {
                    setErrorMessage(response.error);
                    return;
                }

            };
            fetchUsers();
        }
    }, [show, selectedBudget]);
    if (!ready) return null;

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSuccessMessage(null);


        const response = await postRequest('/api/user-budget-access', {
            budgetId: selectedBudget.budgetId,
            userEmail: email,
            role: mode,
        });

        if (response.status === 201) {
            setSuccessMessage(t("userAccess.userAdded"));
            setEmail('');
            const fetchUsers = async () => {
                const response = await getRequest(`/api/user-budget-access/users/${selectedBudget.budgetId}`);
                if (response.status === 200) {
                    setUserBudgetAccessList(response.data);
                }
                if (response?.error) {
                    setErrorMessage(response.error);
                    return;
                }
            };
            await fetchUsers();

            setToEmpty();
        } else if (response?.error) {
            setErrorMessage(response.error);
            return;
        }
    };

    const setToEmpty = () => {
        setTimeout(() => {
            setEmail('');
            setMode('viewer');
            setSuccessMessage('');
        }, 5000);
    }
    const handleDelete = async (userBudgetAccessId) => {
        const response = await deleteRequest(`/api/user-budget-access/${userBudgetAccessId}`);
        if (response.status === 204) {
            setUserBudgetAccessList(userBudgetAccessList.filter((user) => user.userBudgetAccessId !== userBudgetAccessId));
            setSuccessMessage(t("userAccess.userRemoved"));
            setTimeout(() => {
                setSuccessMessage("")
            }, 2000);
        } else if (response?.error) {
            setErrorMessage(response.error);
            return;
        }
    };

    return (
        <Modal
            show={show}
            onHide={() => {
                handleClose();
                if (onModalClose) onModalClose();
            }}
            centered
        > <Modal.Header closeButton>
            <Modal.Title>{t('userAccess.title')}</Modal.Title>
        </Modal.Header>

            {errorMessage && (
                <div className="w-100 px-3 pt-3">
                    <Alert variant="danger" className="w-100 mb-0">
                        {errorMessage}
                    </Alert>
                </div>
            )}

            <Modal.Body>
                {successMessage && <Alert variant="success">{successMessage}</Alert>}
                <h5>{t('userAccess.usersWithAccess')}</h5>
                <ListGroup>
                    <ListGroup.Item>
                        <strong>{selectedBudget?.authorEmail}</strong> - {t(`userAccess.author`)}
                    </ListGroup.Item>
                    {userBudgetAccessList.length > 0 ? (
                        userBudgetAccessList.map((user, index) => (
                            <ListGroup.Item key={index}>
                                <strong>{user.userEmail || t('userAccess.unknownEmail')}</strong> - {t(`userAccess.role.${user.role}`)}
                                <Button
                                    variant="danger"
                                    size="sm"
                                    className="float-end"
                                    onClick={() => handleDelete(user.userBudgetAccessId)}
                                    aria-label={t('userAccess.delete')}
                                >
                                    ✖
                                </Button>
                            </ListGroup.Item>
                        ))
                    ) : (
                        <ListGroup.Item>{t('userAccess.noUsers')}</ListGroup.Item>
                    )}
                </ListGroup>

                <Form onSubmit={handleSubmit}>
                    <Form.Group>
                        <Form.Label>{t('userAccess.selectMode')}</Form.Label>
                        <div>
                            <Form.Check
                                type="radio"
                                label={t('userAccess.role.viewer')}
                                name="role"
                                value="viewer"
                                checked={mode === 'viewer'}
                                onChange={() => setMode('viewer')}
                            />
                            <Form.Check
                                type="radio"
                                label={t('userAccess.role.editor')}
                                name="role"
                                value="editor"
                                checked={mode === 'editor'}
                                onChange={() => setMode('editor')}
                            />
                        </div>
                    </Form.Group>

                    <Form.Group className="mt-3">
                        <Form.Label>{t('userAccess.userEmail')}</Form.Label>
                        <Form.Control
                            type="text"
                            value={email}
                            onChange={(e) => setEmail(e.target.value)}
                            placeholder={t('userAccess.enterEmail')}
                        />
                    </Form.Group>

                    <Modal.Footer>
                        <Button variant="secondary" onClick={handleClose}>
                            {t('userAccess.close')}
                        </Button>
                        <Button variant="primary" type="submit">
                            {t('userAccess.submit')}
                        </Button>
                    </Modal.Footer>
                </Form>
            </Modal.Body>
        </Modal>
    );
};
export default UserBudgetAccessModal;
