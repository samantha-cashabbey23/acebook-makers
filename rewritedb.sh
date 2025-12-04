# This script will drop the dev and test databases and remake them, to save
# headaches with flyway

devdb=acebook_springboot_development
testdb=acebook_springboot_test

dropdb $devdb
dropdb $testdb

createdb $devdb
createdb $testdb
