export interface LoginRequest {
    identifier: string;
    password: string;
}

export interface LoginResponse {
    token: string;
    username: string;
}

export interface ApiError {
    status: number;
    message: string;
}