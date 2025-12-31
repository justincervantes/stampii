<?php

namespace App\Http\Controllers;

use Illuminate\Http\Request;
use App\Registration;

class RegistrationsController extends Controller
{
    public function store() {
        $validatedData = request()->validate([
            'email' => 'required|unique:registrations|max:255'
        ]);
        Registration::create($validatedData);
        return redirect('/');
    }
}
