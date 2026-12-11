#!/bin/bash
# Copyright (c) 2019 VUmc/KWF TraIT2Health-RI
#
# This file is part of iCRFGenerator
#
# iCRFGenerator is free software: you can redistribute it and/or modify
# it under the terms of the GNU General Public License as published by
# the Free Software Foundation, either version 3 of the License, or
# (at your option) any later version.
#
# iCRFGenerator is distributed in the hope that it will be useful,
# but WITHOUT ANY WARRANTY; without even the implied warranty of
# MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
# GNU General Public License for more details.
#
# You should have received a copy of the GNU General Public License
# along with iCRFGenerator. If not, see <http://www.gnu.org/licenses/>

SCRIPTPATH="$( cd "$(dirname "$0")" ; pwd -P )"
cd "$SCRIPTPATH"
xattr -cr * > /dev/null 2>&1
# the bundled Java runtime is built for one type of processor (Apple Silicon); give a clear message if it can't run here
if ! java-runtime/bin/java -version > /dev/null 2>&1; then
    echo "The iCRF Generator could not be started: this version requires a Mac with Apple Silicon (M1 or newer)."
    echo "For a Mac with an Intel processor, please use version 2.2 of the iCRF Generator."
    read -n 1 -s -r -p "Press any key to close this window..."
    exit 1
fi
java-runtime/bin/java --enable-native-access=javafx.graphics --sun-misc-unsafe-memory-access=allow --add-opens=java.base/java.net=ALL-UNNAMED -Dfile.encoding=UTF-8 -cp iCRFGenerator.jar:./lib/* icrfgenerator.CRFGenerator
